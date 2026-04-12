# ImageServlet — Serving Uploaded Files

## Overview

Uploaded images are stored in an **external folder** (`~/learning-logs-uploads/`) that the browser can't access directly. `ImageServlet` is a servlet that reads files from this folder and streams them to the browser, making them accessible via URL.

## The Problem

```
Browser wants:  http://localhost:9090/learning-logs/uploads/cat.jpg
File lives at:  ~/learning-logs-uploads/cat.jpg

The browser can't read your file system directly.
Something needs to bridge the gap.
```

## The Solution

`ImageServlet` maps to `/uploads/*` and serves files from the external folder:

```java
@WebServlet("/uploads/*")
public class ImageServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

        // 1. Extract filename from URL: /uploads/cat.jpg -> "cat.jpg"
        String filename = request.getPathInfo().substring(1);

        // 2. Build the full file path
        String uploadPath = System.getProperty("user.home")
                          + File.separator + "learning-logs-uploads";
        File file = new File(uploadPath, filename);

        // 3. Security check: prevent path traversal attacks
        if (!file.getCanonicalPath().startsWith(
                new File(uploadPath).getCanonicalPath())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // 4. Set the correct Content-Type (image/jpeg, image/png, etc.)
        String contentType = Files.probeContentType(file.toPath());
        response.setContentType(contentType);

        // 5. Stream the file bytes to the browser
        Files.copy(file.toPath(), response.getOutputStream());
    }
}
```

## How It Maps to URLs

```
Request URL                                    File Served
/learning-logs/uploads/cat.jpg            -->  ~/learning-logs-uploads/cat.jpg
/learning-logs/uploads/2025-04-10_dog.png -->  ~/learning-logs-uploads/2025-04-10_dog.png
```

The `/learning-logs` part is the app's context path. The `/uploads/*` part is what `ImageServlet` handles.

## Why Not Use Tomcat Config Instead?

An alternative approach is to configure Tomcat to serve the folder directly:

```xml
<!-- config/uploads.xml -->
<Context docBase="${user.home}/learning-logs-uploads" />
```

This works with the **Cargo plugin** but has problems:
- **Smart Tomcat** (IntelliJ plugin) regenerates all Tomcat config files on every restart, wiping any custom context XML
- **Standalone Tomcat** requires manual setup — copying XML files to `conf/Catalina/localhost/`
- Different Tomcat setups need different configuration steps

`ImageServlet` lives **inside the WAR file**, so it deploys automatically with any Tomcat setup. No external config needed.

## Security: Path Traversal Prevention

Without the security check, an attacker could request:
```
/uploads/../../etc/passwd
```

This would resolve to a file outside the uploads folder. The canonical path check prevents this:

```java
// file = new File(uploadPath, "../../etc/passwd")
// file.getCanonicalPath() = "/etc/passwd"
// uploadPath canonical    = "/Users/you/learning-logs-uploads"
// "/etc/passwd".startsWith("/Users/you/learning-logs-uploads") = false
// -> 403 Forbidden
```

`getCanonicalPath()` resolves `..` and symlinks to the actual path, then we check that the result is still inside the uploads folder.

## Content-Type Detection

```java
String contentType = Files.probeContentType(file.toPath());
// "cat.jpg"  -> "image/jpeg"
// "dog.png"  -> "image/png"
```

The browser needs the `Content-Type` header to know how to display the response. Without it, the browser might try to download the file instead of displaying it as an image.

## JSP Usage

In JSP files, always use `contextPath` when building the image URL:

```jsp
<img src="${pageContext.request.contextPath}/uploads/${entry.image}" />
```

This ensures the URL includes the app's context path (`/learning-logs`), which routes the request through the app's `ImageServlet`.

## Relationship to ImageUtil

```
ImageUtil (upload)                    ImageServlet (serve)
+---------------------------+        +---------------------------+
| Saves file to             |        | Reads file from           |
| ~/learning-logs-uploads/  |        | ~/learning-logs-uploads/  |
| Returns filename to store |        | Streams to browser        |
| in database               |        | via /uploads/* URL        |
+---------------------------+        +---------------------------+

Database stores: "2025-04-10T14-30-00_cat.jpg" (just the filename)
```

`ImageUtil` writes files to the folder. `ImageServlet` reads files from the folder. The database stores just the filename as a VARCHAR string — not the full path or the image bytes.

## How the URL Maps to a File on Disk

The browser can't access your file system. Here's how an `<img>` tag turns into actual image bytes:

```
1. JSP renders:  <img src="/learning-logs/uploads/cat.jpg" />

2. Browser sends: GET /learning-logs/uploads/cat.jpg

3. Tomcat strips context path /learning-logs
   Routes /uploads/cat.jpg to your app

4. ImageServlet catches /uploads/* pattern
   Extracts filename: "cat.jpg"

5. Servlet reads file from disk:
   ~/learning-logs-uploads/cat.jpg

6. Streams bytes back to browser as HTTP response
   Content-Type: image/jpeg
```

The servlet is the **middleman** — it translates a URL into a file path, reads the file, and sends it back through HTTP.

## How This Compares to Production

This tutorial teaches the **core upload pattern** — the same concepts apply in production, but the storage layer changes:

| Concept | This Tutorial | Production |
|---------|--------------|------------|
| **Store files** | Local folder (`~/learning-logs-uploads/`) | Cloud storage (AWS S3, Google Cloud Storage) |
| **Serve files** | `ImageServlet` streams bytes | CDN (CloudFront, Cloudflare) serves directly |
| **DB stores** | Filename (`cat.jpg`) | Full URL (`https://cdn.example.com/cat.jpg`) |
| **Scales to** | Single server | Multiple servers worldwide |

**Why not local folders in production?** If you have 2+ servers behind a load balancer, an image uploaded to server A doesn't exist on server B. Cloud storage is accessible from all servers.

**What stays the same?** The upload flow (multipart form, Part API, validation, unique naming) and the pattern of storing a reference in the database instead of the actual image bytes.
