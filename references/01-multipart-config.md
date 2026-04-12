# @MultipartConfig Annotation

## Overview

The `@MultipartConfig` annotation tells a servlet that it will receive `multipart/form-data` requests (i.e., file uploads). Without this annotation, calling `request.getPart()` throws an exception.

## Syntax

```java
@WebServlet("/upload")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2,   // 2MB
    maxFileSize       = 1024 * 1024 * 10,  // 10MB
    maxRequestSize    = 1024 * 1024 * 50   // 50MB
)
public class UploadServlet extends HttpServlet { ... }
```

## Parameters

| Parameter | Description | Example |
|-----------|-------------|---------|
| `fileSizeThreshold` | Size in bytes before the file is written from memory to a temp file on disk | `1024 * 1024 * 2` (2MB) |
| `maxFileSize` | Maximum size in bytes for a single uploaded file | `1024 * 1024 * 10` (10MB) |
| `maxRequestSize` | Maximum size in bytes for the entire multipart request (all files + form fields) | `1024 * 1024 * 50` (50MB) |

## How It Works

1. Browser sends a `multipart/form-data` POST request
2. The servlet container checks the `@MultipartConfig` limits
3. If the file is smaller than `fileSizeThreshold`, it stays in memory
4. If larger, it is written to a temporary file on disk
5. If any limit is exceeded, the container throws an `IllegalStateException`

## Common Mistakes

| Mistake | Result |
|---------|--------|
| Forgetting `@MultipartConfig` entirely | `request.getPart()` throws an exception |
| Setting `maxFileSize` too small | Large images are rejected silently |
| Confusing `maxFileSize` vs `maxRequestSize` | `maxFileSize` = per file, `maxRequestSize` = entire form |

## Relationship to the Form

The `@MultipartConfig` annotation on the **servlet** works together with `enctype="multipart/form-data"` on the **HTML form**:

```
HTML Form (client-side)                  Servlet (server-side)
enctype="multipart/form-data"    --->    @MultipartConfig(...)
<input type="file" name="image"> --->    request.getPart("image")
```

Both are required. The form tells the browser to encode files as multipart data. The annotation tells the servlet to decode that data.
