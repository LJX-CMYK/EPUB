package com.example.demo.controller;
import com.example.demo.entity.Booktable;
import com.example.demo.service.BookService;
import nl.siegmann.epublib.domain.Book;
import nl.siegmann.epublib.domain.TOCReference;
import nl.siegmann.epublib.epub.EpubReader;
import org.jsoup.Jsoup;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.core.io.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import org.jsoup.nodes.Document;
import java.io.File;
import java.nio.file.Files;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.net.URLConnection;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.jsoup.nodes.Element;
import org.springframework.web.context.request.async.DeferredResult;
import org.springframework.data.redis.core.RedisTemplate;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private static final Logger log = LoggerFactory.getLogger(BookController.class);
    private final BookService bookService;
    private final Path rootDir = Paths.get("E:\\novel\\epub").toAbsolutePath().normalize();
    public BookController(BookService bookService) {this.bookService = bookService;}
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 缓存过期时间设置(24小时)
    private static final long CACHE_EXPIRE_HOURS = 24;
    @PostMapping
    public ResponseEntity<?> registerBook(@RequestBody Booktable booktable)
    {
        try
        {
            Booktable savedBook = bookService.registerBook(booktable);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedBook);
        }
        catch (RuntimeException e)
        {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @DeleteMapping("/delete-books")//删除书籍
    public ResponseEntity<?>deleteBooktableByBookname (@RequestParam String bookname)
    {
              if(bookService.existsByBookname(bookname))
            {
                bookService.deleteBooktableByBookname(bookname);
                return ResponseEntity.noContent().build(); // 204: 成功删除[6](@ref)
            }
            return ResponseEntity.notFound().build();
    }
    @GetMapping
    public List<Booktable> getAllBooks()//所有图书信息
    {
        return bookService.getAllBooks();
    }
    @GetMapping("/image")//返回图片二进制
    public ResponseEntity<Resource> getImage(@RequestParam String url)
    {
        try {
            // 1. URL解码路径参数（解决特殊字符和编码问题）[9,10](@ref)
            String imageurl= "E:\\novel\\Picture\\" +url;
            String decodedUrl = URLDecoder.decode(imageurl, StandardCharsets.UTF_8.name());
            // 2. 移除路径开头的非法字符（如?）[1,5](@ref)
            String cleanUrl = decodedUrl.replaceFirst("^[?]+", "");
            // 3. 转换为标准Path对象（兼容JAR环境）[5,8](@ref)
            Path filePath = Paths.get(cleanUrl).normalize();
            Resource resource = new FileSystemResource(filePath);

            // 4. 校验文件是否存在
            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            // 5. 动态检测MIME类型并返回
            String filename = filePath.getFileName().toString();
            String mimeType = URLConnection.guessContentTypeFromName(filename);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(mimeType))
                    .body(resource);

        } catch (UnsupportedEncodingException e) {
            return ResponseEntity.badRequest().body(null); // 编码异常处理
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build(); // 其他异常
        }
    }
    @GetMapping("/book")//书名查询书籍
    public List<Booktable>getBooktableByBookname(@RequestParam String bookname)
    {
        return bookService.getBooktableByBookname(bookname);
    }
    @GetMapping("/like-book")//查询书籍
    public List<Booktable>getBooktablesByBookname(@RequestParam String bookname)
    {
        System.out.println("bookname值"+bookname);
        return bookService.getBooktablesByBookname(bookname);
    }
    @GetMapping("/url")//图片路径
    public Optional<String> getUrlByBookname(@RequestParam String bookname)
    {
        return bookService.getUrlByBookname(bookname);
    }
    @GetMapping("/txt")//图片路径
    public Optional<String> getTxtByBookname(@RequestParam String bookname)
    {
        return bookService.getTxtByBookname(bookname);
    }
    @GetMapping("/epub")//下载书籍
    public ResponseEntity<Resource> getEpub(@RequestParam String path)
    {
        path="E:\\novel\\epub\\"+path.replace("\\", File.separator).replace("/", File.separator);
        File file = new File(path);
        if (!file.exists() || !file.isFile() || !file.canRead())
        {
            return ResponseEntity.notFound().build();
        }
        // 3. 打印文件真实大小（确认服务端文件非空）
        System.out.println("服务端文件大小: " + file.length() + " bytes");
        // 4. 显式设置 Content-Length（避免框架自动计算错误）
        Resource resource = new FileSystemResource(file);
        return ResponseEntity.ok()
                .contentLength(file.length()) // 关键：手动设置响应体长度
                .contentType(MediaType.parseMediaType("application/epub+zip"))
                .header("Content-Disposition", "inline; filename=\"" + file.getName() + "\"")
                .body(resource);
    }
    @GetMapping("/parse")//解析epub
    public DeferredResult<ResponseEntity<?>> parseEpub(@RequestParam String path)
    {
        // 创建DeferredResult，设置30秒超时（避免前端长时间等待）
        DeferredResult<ResponseEntity<?>> deferredResult = new DeferredResult<>(30000L);
        //检查是否有缓存
        String cacheKey = generateCacheKey(path);
        Map<String, Object> cachedResult = (Map<String, Object>) redisTemplate.opsForValue().get(cacheKey);
        if (cachedResult != null)
        {
            // 如果有缓存，直接返回缓存内容
            log.info("使用Redis缓存内容，路径: {}, 缓存键: {}", path, cacheKey);
            deferredResult.setResult(ResponseEntity.ok(cachedResult));
            return deferredResult;
        }
        log.info("未找到Redis缓存，开始解析文件，路径: {}, 缓存键: {}", path, cacheKey);
        // 调用异步方法处理解析逻辑
        parseEpubAsync(path)
                .whenComplete((result, ex) -> {
                    if (ex != null)
                    {
                        // 处理异常（文件不存在/解析失败）
                        if (ex.getMessage().contains("文件不存在"))
                        {
                            deferredResult.setResult(ResponseEntity.notFound().build());
                        }
                        else
                        {
                            deferredResult.setResult(ResponseEntity.status(500)
                                    .body("解析失败：" + ex.getMessage()));
                        }
                    }
                    else
                    {
                        // 处理成功结果
                        redisTemplate.opsForValue().set(
                                cacheKey,
                                result,
                                CACHE_EXPIRE_HOURS,
                                TimeUnit.HOURS
                        );
                        deferredResult.setResult(ResponseEntity.ok(result));
                    }
                });

        // 超时处理
        deferredResult.onTimeout(() -> deferredResult.setResult(ResponseEntity.status(504).body("解析超时，请重试")));
        return deferredResult;
    }
    // 生成缓存键，使用安全处理后的路径作为唯一标识
    private String generateCacheKey(String path)
    {
        try {
            // 使用安全处理后的路径作为缓存键
            Path epubPath = resolveSafePath(path);
            return "epub:content:" + epubPath.toString().replaceAll("[\\\\/:*?\"<>|]", "_");
        } catch (Exception e) {
            // 如果路径处理失败，使用原始路径的哈希值作为备选键
            return "epub:content:hash:" + Integer.toHexString(path.hashCode());
        }
    }
    // 添加缓存清除接口，方便手动刷新缓存
    @DeleteMapping("/cache/clear")
    public ResponseEntity<?> clearCache(@RequestParam String path)
    {
        String cacheKey = generateCacheKey(path);
        redisTemplate.delete(cacheKey);
        return ResponseEntity.ok().body("缓存已清除");
    }
    // 核心：异步解析方法
    @Async("epubExecutor")
   //解析文本内容
    public CompletableFuture<Map<String, Object>> parseEpubAsync(String path )
    {
        try {
            // 1. 安全处理路径（防止路径遍历攻击）
            Path epubPath = resolveSafePath(path);

            // 2. 解析EPUB文件（复用你原有的核心逻辑）
            try (FileInputStream fis = new FileInputStream(epubPath.toFile())) {
                EpubReader reader = new EpubReader();
                Book book = reader.readEpub(fis);
                // 提取元数据
                Map<String, Object> metadata = new HashMap<>();
                metadata.put("title", book.getTitle());
                metadata.put("authors", book.getMetadata().getAuthors().stream()
                        .map(author -> author.getFirstname() + " " + author.getLastname())
                        .collect(Collectors.toList()));
                // 收集所有图片资源并转换为base64
                Map<String, String> imageBase64Map = new HashMap<>();
                for (nl.siegmann.epublib.domain.Resource resource : book.getResources().getAll()) {
                    String href = resource.getHref();
                    String mediaType = resource.getMediaType() != null ? resource.getMediaType().getName() : "";
                    if (mediaType.startsWith("image/")) {
                        try {
                            byte[] imageData = resource.getData();
                            String base64Data = Base64.getEncoder().encodeToString(imageData);
                            String dataUri = "data:" + mediaType + ";base64," + base64Data;
                            imageBase64Map.put(href, dataUri);
                        } catch (Exception e) {
                            log.error("处理图片资源失败: {}", href, e);
                        }
                    }
                }
                // 创建章节映射（保持顺序）
                Map<String, Map<String, Object>> chapters = new LinkedHashMap<>();
                List<TOCEntry> tocEntries = extractAllTocEntries(book.getTableOfContents().getTocReferences());
                validateTocStructure(tocEntries);
                Map<String, TOCEntry> tocMap = new HashMap<>();
                tocEntries.forEach(entry -> tocMap.put(entry.getFullHref(), entry));

                Map<String, List<TOCEntry>> fileChapterMap = new HashMap<>();
                for (TOCEntry entry : tocEntries)
                {
                    String href = entry.getBaseHref();
                    if (!fileChapterMap.containsKey(href)) {
                        fileChapterMap.put(href, new ArrayList<>());
                    }
                    fileChapterMap.get(href).add(entry);
                }
                Map<TOCEntry, String> chapterEndAnchorMap = new HashMap<>();
                for (Map.Entry<String, List<TOCEntry>> fileEntry : fileChapterMap.entrySet()) {
                    List<TOCEntry> fileChapters = fileEntry.getValue();
                    for (int i = 0; i < fileChapters.size(); i++) {
                        TOCEntry current = fileChapters.get(i);
                        // 若当前章节无锚点，且存在下一个章节
                        if (!current.hasAnchor() && i < fileChapters.size() - 1) {
                            TOCEntry next = fileChapters.get(i + 1);
                            // 若下一个章节有锚点，则将其锚点作为当前章节的结束边界
                            if (next.hasAnchor())
                            {
                                chapterEndAnchorMap.put(current, next.getAnchor());
                                //log.info("为无锚点章节设置边界 - 章节: {}, 结束边界锚点: {}",current.getTitle(), next.getAnchor());
                            }
                        }
                    }
                }
                // 缓存所有HTML资源内容
                Map<String, String> contentCache = new HashMap<>();
                for (nl.siegmann.epublib.domain.Resource resource : book.getContents())
                {
                  //  String href = resource.getHref();
                    String mediaType = resource.getMediaType() != null
                            ? resource.getMediaType().getName()
                            : "未知媒体类型";
                  //  log.info("处理内容资源 - href: {}, mediaType: {}", href, mediaType);
                    if (mediaType.contains("html"))
                    {
                        try
                        {
                            String content = new String(resource.getData(), StandardCharsets.UTF_8);
                            content = replaceImagesWithBase64(content, resource.getHref(), imageBase64Map);
                            contentCache.put(resource.getHref(), content);
                            if ("text00001.html".equals(resource.getHref())) {
                                //log.info("成功缓存text00001.html，内容长度: {}", content.length());
                            }
                           // log.info("成功缓存HTML资源: {}", href);
                        }
                        catch (IOException e)
                        {
                           // log.error("读取资源失败: {}", resource.getHref(), e);
                        }
                    }
                    else
                    {
                       // log.info("跳过非HTML资源: {}", href);
                    }
                }
                // 按目录结构处理章节
                for (TOCEntry tocEntry : tocEntries)
                {
                    String href = tocEntry.getBaseHref();

                    if (isTocFile(tocEntry.getTitle()))
                    {
                        continue; // 直接跳过，不执行后续添加逻辑
                    }
                    //log.info("处理TOC条目: {} -> {}#{}", tocEntry.getTitle(), href, tocEntry.getAnchor());
                    if (tocEntry.hasAnchor())
                    {
                        String chapterKey = href + "#" + tocEntry.getAnchor();
                        if (!chapters.containsKey(chapterKey))
                        {
                            int currentIndex = tocEntries.indexOf(tocEntry);
                            TOCEntry nextEntry = (currentIndex < tocEntries.size() - 1) ?
                                    tocEntries.get(currentIndex + 1) : null;
                            Map<String, Map<String, Object>> subChapters = extractAnchorChapter(
                                    contentCache.get(href), href, tocEntry,nextEntry);
                            subChapters.forEach(chapters::put);
                        }
                    }
                    else
                    {
                        if (!chapters.containsKey(href))
                        {
                            Map<String, Object> chapter = new HashMap<>();
                            chapter.put("title", tocEntry.getTitle());
                            String content = contentCache.get(href);

                            int currentIndex = tocEntries.indexOf(tocEntry);
                            TOCEntry nextEntry = (currentIndex < tocEntries.size() - 1) ?
                                    tocEntries.get(currentIndex + 1) : null;

                            content = extractContentForChapter(content, tocEntry, nextEntry, contentCache);

                            chapter.put("content", content);
                            chapters.put(href, chapter);
                            //log.info("处理无锚点章节: {}, href: {}, 内容是否为空: {}",tocEntry.getTitle(), href, contentCache.get(href) == null);
                        }
                        else
                        {
                           // log.info("章节已存在，跳过: {}, href: {}", tocEntry.getTitle(), href);
                        }
                    }
                }

                // 添加未包含在目录中的HTML文件
                for (Map.Entry<String, String> entry : contentCache.entrySet())
                {
                    String href = entry.getKey();
                   // log.info("检查未在目录中的资源: {}，是否已存在于chapters: {}",href, chapters.containsKey(href));
                    if (!chapters.containsKey(href))
                    {
                        String title = tocMap.containsKey(href) ?
                                tocMap.get(href).getTitle() :
                                extractTitleFromContent(entry.getValue(), href);
                        if ("text00000".equals(title))
                        {
                            continue; // 跳过，不添加该章节
                        }
                        if (href.toLowerCase().contains("cover.xhtml"))
                        {
                            continue; // 跳过该文件，不生成章节
                        }
                        Map<String, Object> chapter = new HashMap<>();
                        chapter.put("title", title);
                        chapter.put("content", entry.getValue());
                        chapters.put(href, chapter);
                    }
                }
                // 组装响应
                Map<String, Object> response = new HashMap<>();
                response.put("metadata", metadata);
                response.put("chapters", chapters);
                return CompletableFuture.completedFuture(response);
            }
        }
        catch (Exception e)
        {
            log.error("解析EPUB失败", e);
            return CompletableFuture.failedFuture(e); // 异常封装，供Controller处理
        }
    }
    // 路径安全处理
    private Path resolveSafePath(String userPath) throws Exception
    {
        // 过滤危险字符（../、..\等）
        String sanitizedPath = userPath.replace("..", "")
                .replace("\\", "")
                .replace("/", "");
        // 解析并验证路径（确保在根目录下）
        Path resolvedPath = rootDir.resolve(sanitizedPath).toAbsolutePath().normalize();
        if (!resolvedPath.startsWith(rootDir)) {
            throw new SecurityException("非法路径访问");
        }
        if (!Files.exists(resolvedPath) || !Files.isRegularFile(resolvedPath)) {
            throw new IOException("文件不存在");
        }
        return resolvedPath;
    }
    private String replaceImagesWithBase64(String content, String resourceHref, Map<String, String> imageBase64Map)
    {
        Document doc = Jsoup.parse(content);
        Elements images = doc.select("img");
        String baseDir = "";
        int lastSlashIndex = resourceHref.lastIndexOf('/');
        if (lastSlashIndex != -1) {
            baseDir = resourceHref.substring(0, lastSlashIndex + 1);
        }
        for (Element img : images) {
            String src = img.attr("src");
            if (src.isEmpty()) continue;
            String imageHref;
            if (src.startsWith("/")) {
                imageHref = src.substring(1);
            } else {
                imageHref = baseDir + src;
            }
            imageHref = normalizePath(imageHref);
            if (imageBase64Map.containsKey(imageHref)) {
                img.attr("src", imageBase64Map.get(imageHref));
            } else {
                log.warn("未找到图片资源: {}", imageHref);
                img.attr("src", "data:image/svg+xml;utf8,<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"100\" height=\"100\" viewBox=\"0 0 24 24\"><text x=\"5\" y=\"20\" fill=\"gray\">图片缺失</text></svg>");
            }
        }
        return doc.body().html();
    }
    private String normalizePath(String path)
    {
        String[] segments = path.split("/");
        Deque<String> deque = new ArrayDeque<>();
        for (String segment : segments) {
            if (segment.equals(".") || segment.isEmpty())
            {

            } else if (segment.equals(".."))
            {

                if (!deque.isEmpty()) {
                    deque.pop();
                }
            } else {
                deque.push(segment);
            }
        }
        List<String> normalizedSegments = new ArrayList<>(deque);
        Collections.reverse(normalizedSegments);
        return String.join("/", normalizedSegments);
    }
    private static class TOCEntry
    {
        private final String baseHref;
        private final String anchor;
        private final String title;
        public TOCEntry(String baseHref, String anchor, String title)
        {
            this.baseHref = baseHref;
            this.anchor = anchor;
            this.title = title;
        }
        public String getBaseHref() { return baseHref; }
        public String getAnchor() { return anchor; }
        public String getTitle() { return title; }
        public String getFullHref() { return anchor.isEmpty() ? baseHref : baseHref + "#" + anchor; }
        public boolean hasAnchor() { return anchor != null && !anchor.isEmpty(); }
    }
    private List<TOCEntry> extractAllTocEntries(List<TOCReference> tocRefs)
    {
        List<TOCEntry> entries = new ArrayList<>();
        extractTocEntriesRecursive(tocRefs, entries, true);
        // 添加调试日志验证TOC顺序
        //log.info("=== TOC条目顺序验证 ===");
        for (int i = 0; i < entries.size(); i++) {
            TOCEntry entry = entries.get(i);
            //log.info("TOC[{}]: {} -> {}#{}", i, entry.getTitle(), entry.getBaseHref(), entry.getAnchor());
        }
        //log.info("=== 共 {} 个TOC条目 ===", entries.size());

        return entries;
    }
    private void extractTocEntriesRecursive(List<TOCReference> tocRefs, List<TOCEntry> entries, boolean filterToc)
    {
        for (TOCReference ref : tocRefs)
        {
            //log.info("处理TOCReference - 标题: {}, 子条目数量: {}",ref.getTitle(), ref.getChildren().size());
            nl.siegmann.epublib.domain.Resource resource = ref.getResource();
            if (resource == null)
            {
               // log.warn("TOCReference[{}] 未关联任何资源", ref.getTitle());
            }
            else
            {
                //log.info("TOCReference[{}] 关联资源: {}",ref.getTitle(), resource.getHref());
            }
            if (resource != null)
            {
                String baseHref = resource.getHref();
                String anchor = parseAnchor(ref.getCompleteHref());
                String title = ref.getTitle();
                if (filterToc && isTocFile(title))
                {
                    //log.info("TOCReference[{}] 被识别为目录文件，跳过处理", title);
                    continue; // 跳过目录类条目，不加入entries
                }
                if (baseHref.toLowerCase().endsWith("cover.xhtml"))
                {
                    log.info("TOCReference[{}] 关联封面文件，跳过处理", title);
                    continue; // 跳过 cover.xhtml 相关的 TOC 条目
                }
                entries.add(new TOCEntry(baseHref, anchor, ref.getTitle()));
            }
            if (!ref.getChildren().isEmpty())
            {
                log.info("递归处理TOCReference[{}]的子条目，共{}个",
                        ref.getTitle(), ref.getChildren().size());
                extractTocEntriesRecursive(ref.getChildren(), entries,filterToc);
            }
        }
    }
    private boolean isTocFile(String title)
    {
        if (title == null || title.isEmpty()) return false;
        String lowerTitle = title.toLowerCase();
        return lowerTitle.contains("目录") || lowerTitle.contains("contents") ||
                lowerTitle.contains("toc") || lowerTitle.contains("table of content")|| lowerTitle.contains("text00000")||lowerTitle.contains("cover.xhtml");

    }
    private String parseAnchor(String completeHref)
    {
        if (completeHref == null || completeHref.isEmpty()) return "";
        int anchorIndex = completeHref.indexOf('#');
        return anchorIndex != -1 ? completeHref.substring(anchorIndex + 1) : "";
    }
    private Map<String, Map<String, Object>> extractAnchorChapter(String content, String baseHref, TOCEntry tocEntry,TOCEntry nextEntry)
    {
        Map<String, Map<String, Object>> subChapters = new HashMap<>();
        try {
            Document doc = Jsoup.parse(content);
            Element anchorElement = findAnchorElement(doc, tocEntry.getAnchor());
            if (anchorElement == null)
            {
               // log.info("未找到锚点元素: {}", tocEntry.getAnchor());
                return subChapters;
            }
           // log.info("处理章节: {}, 锚点: {}, 标签: {}",tocEntry.getTitle(), tocEntry.getAnchor(), anchorElement.tagName());
            List<Element> chapterElements = new ArrayList<>();
            chapterElements.add(anchorElement);
            // 简化的边界检测：遇到任何h1-h6标题就停止
            Element current = anchorElement.nextElementSibling();
            int elementCount = 0;
            while (current != null&& elementCount <100000)
            {
                elementCount++;
              //  log.info("当前元素标签: {}, 类名: {}, 文本前20字符: {}",current.tagName(), current.className(),current.text().substring(0, Math.min(20, current.text().length())));
                // 关键修改：遇到任何标题元素都停止（避免包含下一章）
                if (isChapterBoundary(current, nextEntry))
                {
                //    log.info("遇到标题元素: {} - {}, 停止收集",current.tagName(), current.text().substring(0, Math.min(20, current.text().length())));
                    break;
                }
                chapterElements.add(current);
                current = current.nextElementSibling();
            }
            //log.info("章节 {} 收集了 {} 个元素", tocEntry.getTitle(), chapterElements.size());
            StringBuilder chapterContent = new StringBuilder();
            for (Element el : chapterElements)
            {
                chapterContent.append(el.outerHtml());
            }

            if (chapterContent.length() > 0)
            {
                String chapterKey = baseHref + "#" + tocEntry.getAnchor();
                Map<String, Object> subChapter = new HashMap<>();
                subChapter.put("title", tocEntry.getTitle());
                subChapter.put("content", chapterContent.toString());
                subChapters.put(chapterKey, subChapter);
                //log.info("成功创建锚点章节: {}, 内容长度: {}", chapterKey, chapterContent.length());
            }
        }
        catch (Exception e)
        {
            log.error("提取锚点章节失败: {}", tocEntry.getFullHref(), e);
        }
        return subChapters;
    }
    // 新增的辅助方法
    private Element findAnchorElement(Document doc, String anchor)
    {
        Element element = doc.getElementById(anchor);
        if (element == null)
        {
            element = doc.selectFirst("[name='" + anchor + "']");
        }
       // log.info("查找锚点 {}，结果: {}", anchor, element != null);
        return element;
    }
    private String extractTitleFromContent(String content, String href)
    {
        try {
            if (content.toLowerCase().contains("<title>")) {
                Pattern pattern = Pattern.compile("<title>(.*?)</title>", Pattern.CASE_INSENSITIVE);
                Matcher matcher = pattern.matcher(content);
                if (matcher.find()) {
                    return matcher.group(1).trim();
                }
            }
            Pattern h1Pattern = Pattern.compile("<h1[^>]*>(.*?)</h1>", Pattern.CASE_INSENSITIVE);
            Matcher h1Matcher = h1Pattern.matcher(content);
            if (h1Matcher.find()) {
                String h1Content = h1Matcher.group(1);
                return h1Content.replaceAll("<[^>]+>", "").trim();
            }
        } catch (Exception e) {
            log.warn("从内容提取标题失败: {}", href, e);
        }
        return href.contains("/") ?
                href.substring(href.lastIndexOf('/') + 1).replace(".html", "") :
                href.replace(".html", "");
    }
    private String extractContentForChapter(String content, TOCEntry currentEntry, TOCEntry nextEntry, Map<String, String> contentCache)
    {
        try {
            Document doc = Jsoup.parse(content);
            Element startElement = null;
            // 查找当前章节的起始点
            if (currentEntry.hasAnchor())
            {
                startElement = findAnchorElement(doc, currentEntry.getAnchor());
            }
            else
            {
                // 无锚点章节从文件开头开始
                startElement = doc.body().firstElementChild();
            }
            if (startElement == null)
            {
                log.warn("未找到章节起始点: {}", currentEntry.getTitle());
                return content;
            }
            // 确定结束边界
            Element endElement = null;
            if (nextEntry != null && nextEntry.getBaseHref().equals(currentEntry.getBaseHref()))
            {
                // 下一个章节在同一个文件中
                if (nextEntry.hasAnchor())
                {
                    endElement = findAnchorElement(doc, nextEntry.getAnchor());
                }
            }
            // 收集章节内容
            List<Element> chapterElements = new ArrayList<>();
            Element current = startElement;
            while (current != null)
            {
                // 如果遇到结束边界，停止收集
                if (endElement != null && current.equals(endElement))
                {
                    break;
                }
                chapterElements.add(current);
                // 检查是否到达文件末尾或下一个章节边界
                if (shouldStopCollecting(current, nextEntry))
                {
                    break;
                }
                current = current.nextElementSibling();
            }
            // 拼接内容
            StringBuilder chapterContent = new StringBuilder();
            for (Element el : chapterElements) {
                chapterContent.append(el.outerHtml());
            }
            //log.info("章节 {} 提取了 {} 个元素", currentEntry.getTitle(), chapterElements.size());
            return chapterContent.toString();

        } catch (Exception e) {
            log.error("提取章节内容失败: {}", currentEntry.getTitle(), e);
            return content;
        }
    }
    private boolean isChapterBoundary(Element element, TOCEntry nextEntry)
    {
        // 标题元素可能是边界
        if (element.tagName().matches("h[1-6]")) {
            return true;
        }
        // 特定的CSS类可能是章节分隔
        if (element.hasClass("chapter") || element.hasClass("section") ||
                element.hasClass("part")) {
            return true;
        }

        // 如果元素包含下一个章节的锚点
        if (nextEntry != null && element.hasAttr("id")) {
            String id = element.attr("id");
            if (id.equals(nextEntry.getAnchor())) {
                return true;
            }
        }

        return false;
    }
    private boolean shouldStopCollecting(Element current, TOCEntry nextEntry)
    {
        // 遇到标题元素可能是下一章的开始
        if (current.tagName().matches("h[1-6]")) {
            String text = current.text().trim();
            // 如果这个标题可能是下一章的标题，停止收集
            if (nextEntry != null && text.contains(nextEntry.getTitle())) {
                return true;
            }
        }
        return false;
    }
    // 添加TOC结构验证方法
    private void validateTocStructure(List<TOCEntry> tocEntries)
    {

        // 检查重复的锚点
        Map<String, List<TOCEntry>> anchorMap = new HashMap<>();
        for (TOCEntry entry : tocEntries)
        {
            String fullHref = entry.getFullHref();
            anchorMap.computeIfAbsent(fullHref, k -> new ArrayList<>()).add(entry);
        }
        // 输出重复项
        anchorMap.entrySet().stream()
                .filter(entry -> entry.getValue().size() > 1)
                .forEach(entry ->
                        log.warn("发现重复的TOC条目: {} -> 出现 {} 次",
                                entry.getKey(), entry.getValue().size()));
    }
    @PostMapping("/savebookimage")//保存封面
    public ResponseEntity<String> savebookimage(@RequestBody byte[] fileData, @RequestParam String fileName)
    {
        String baseDir = "E:\\novel\\Picture";
        Path dirPath = Paths.get(baseDir);
        try {
            // 2. 确保目录存在
            if (!Files.exists(dirPath))
            {
                Files.createDirectories(dirPath);
            }
            // 3. 构建完整文件路径
            Path filePath = dirPath.resolve(fileName);
            // 4. 写入二进制数据到文件
            Files.write(filePath, fileData);
            // 5. 返回成功响应
            return ResponseEntity.ok("文件保存成功: " + filePath.toString());
        }
        catch (IOException e)
        {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("文件保存失败: " + e.getMessage());
        }
    }
    @PostMapping("/saveepub")//保存文件
    public ResponseEntity<String> saveepub(@RequestBody byte[] fileData, @RequestParam String fileName)
    {
        String baseDir = "E:\\novel\\epub";
        Path dirPath = Paths.get(baseDir);
        try {
            // 2. 确保目录存在
            if (!Files.exists(dirPath))
            {
                Files.createDirectories(dirPath);
            }
            // 3. 构建完整文件路径
            Path filePath = dirPath.resolve(fileName);
            // 4. 写入二进制数据到文件
            Files.write(filePath, fileData);
            // 5. 返回成功响应
            return ResponseEntity.ok("文件保存成功: " + filePath);
        }
        catch (IOException e)
        {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("文件保存失败: " + e.getMessage());
        }
    }
    @PutMapping("/update-book")
    public ResponseEntity<?>UpdateBookByBookname(@RequestParam String bookname,@RequestParam String newbookname, @RequestParam String url,@RequestParam  String bookdata,@RequestParam  String txt)
    {
        if(url.isBlank()|| url.isEmpty()||bookname.isBlank()|| bookname.isEmpty()||bookdata.isBlank()|| bookdata.isEmpty()||txt.isBlank()|| txt.isEmpty())
        {
            return ResponseEntity.notFound().build(); // 404: 更新失败
        }
        else
        {
                    bookService.UpdateBookByBookname(bookname,newbookname,url,bookdata,txt);
                    return ResponseEntity.ok().build(); // 成功返回200
        }
    }
}

