# File Upload Pattern

## Overview

This reference describes the complete file upload flow used in this project — from the HTML form through the servlet to the file system. The pattern separates concerns: the JSP handles the UI, the servlet handles the request, and a utility class (ImageUtil) handles the file I/O.

## The Three Layers

```
Browser                    Servlet                     ImageUtil
+-------------------+      +-------------------+      +-------------------+
| <form enctype=    | ---> | @MultipartConfig  | ---> | uploadImage()     |
|  "multipart/      |      | getPart("image")  |      |   validate name   |
|   form-data">     |      | ImageUtil          |      |   validate ext    |
| <input type="file"|      |   .uploadImage()  |      |   unique filename |
|  name="image">    |      |                   |      |   create dir      |
+-------------------+      +-------------------+      |   write file      |
                                                       |   return filename |
                                                       +-------------------+
```

## Step-by-Step Flow

### 1. HTML Form (JSP)

```html
<form action="${pageContext.request.contextPath}/entry"
      method="post"
      enctype="multipart/form-data">

    <input type="file" name="image" accept=".jpg,.jpeg,.png" />
    <button type="submit">Save</button>
</form>
```

Key attributes:
- `enctype="multipart/form-data"` — tells the browser to encode files as binary data
- `type="file"` — shows a file picker dialog
- `accept=".jpg,.jpeg,.png"` — browser-side hint (not enforced server-side)

### 2. Servlet

```java
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2,
    maxFileSize       = 1024 * 1024 * 10,
    maxRequestSize    = 1024 * 1024 * 50
)
public class EntryServlet extends HttpServlet {

    protected void doPost(...) {
        Part imagePart = request.getPart("image");
        String imagePath = ImageUtil.uploadImage(imagePart);

        if (imagePath == null) {
            imagePath = "static/images/book.png";  // fallback
        }

        entry.setImage(imagePath);
    }
}
```

### 3. ImageUtil

```java
public class ImageUtil {
    public static String uploadImage(Part imagePart) {
        // Validate filename
        // Validate extension (.jpg, .jpeg, .png)
        // Generate unique name with timestamp
        // Build external upload folder path
        // Create directory if needed
        // Write file to disk
        // Return just the filename (e.g., "2025-04-10T14-30-00_cat.jpg")
    }
}
```

## File Storage Location

Files are stored in an **external folder** outside the project:

```
~/learning-logs-uploads/            <- uploaded files go here
  2025-04-10T14-30-00_cat.jpg
  2025-04-10T15-00-00_dog.png
```

This folder is located at `System.getProperty("user.home") + "/learning-logs-uploads/"` which resolves to:
- **Mac/Linux:** `/Users/yourname/learning-logs-uploads/`
- **Windows:** `C:\Users\yourname\learning-logs-uploads\`

Files persist across `mvn clean` rebuilds because they are outside the project.

### How Uploaded Images Are Served

`ImageServlet` (provided) serves files from the external folder via the `/uploads/*` URL pattern:

```
Browser                              ImageServlet
GET /learning-logs/uploads/cat.jpg   Reads ~/learning-logs-uploads/cat.jpg
                                     Streams file bytes back with Content-Type header
```

The servlet:
1. Extracts the filename from the URL
2. Reads the file from `~/learning-logs-uploads/`
3. Checks that the file is inside the uploads folder (security)
4. Sets the `Content-Type` header (e.g., `image/jpeg`)
5. Streams the bytes to the browser

> **No external Tomcat config needed.** `ImageServlet` is part of the app, so it works with Cargo, Smart Tomcat, and standalone Tomcat automatically.

See `references/04-image-servlet.md` for a detailed explanation of how `ImageServlet` works.

## Unique Filename Strategy

```java
String uniqueName = LocalDateTime.now().toString().replace(":", "-") + "_" + fileName;
// Result: "2025-04-10T14-30-00.123_cat.jpg"
```

Why? If two users upload files named `cat.jpg`, the timestamp prefix prevents name collisions.

## Displaying Uploaded Images

In the JSP, uploaded images are served via the `ImageServlet`:

```jsp
<img src="${pageContext.request.contextPath}/uploads/${entry.image}" alt="Entry photo" />
```

This resolves to something like:
```
/learning-logs/uploads/2025-04-10T14-30-00_cat.jpg
```

> **Always use `${pageContext.request.contextPath}`** — without it, the URL won't include the app's context path and the request won't reach `ImageServlet`.

The fallback image (book.png) is served from the app's static folder:

```jsp
<img src="${pageContext.request.contextPath}/static/images/book.png" alt="Default photo" />
```

## Database Storage

The database stores **just the filename** as a VARCHAR string — not the full path or actual image bytes:

```sql
INSERT INTO entries (title, text, image, ...) VALUES (?, ?, '2025-04-10T14-30-00_cat.jpg', ...)
```

No schema changes are needed. The `image` column previously stored a URL string; now it stores a filename.

## Fallback Image

When no image is uploaded, the entry uses a default:

```java
if (imagePath == null) {
    imagePath = "static/images/book.png";
}
```

The JSP uses `c:choose` to handle both cases:

```jsp
<c:choose>
    <c:when test="${not empty entry.image and entry.image ne 'static/images/book.png'}">
        <img src="${pageContext.request.contextPath}/uploads/${entry.image}" />
    </c:when>
    <c:otherwise>
        <img src="${pageContext.request.contextPath}/static/images/book.png" />
    </c:otherwise>
</c:choose>
```

> **What does `ne` mean?** `ne` is the EL (Expression Language) operator for **"not equal"** — equivalent to `!=` in Java. EL provides word-based comparison operators because `<` and `>` conflict with HTML/XML tags:
>
> | EL Operator | Java Equivalent | Meaning |
> |-------------|-----------------|---------|
> | `eq` | `==` | equals |
> | `ne` | `!=` | not equal |
> | `lt` | `<` | less than |
> | `gt` | `>` | greater than |
> | `le` | `<=` | less than or equal |
> | `ge` | `>=` | greater than or equal |

## Edit Handler: Image Replacement

When editing an entry, the user may or may not upload a new image:

```java
Part imagePart = request.getPart("image");
String imagePath = ImageUtil.uploadImage(imagePart);

if (imagePath != null) {
    // New image uploaded — delete the old file from disk
    ImageUtil.deleteImage(existing.getImage());
} else {
    // No new image — keep the existing one
    imagePath = existing.getImage();
}

entry.setImage(imagePath);
```

`deleteImage()` removes the old file from `~/learning-logs-uploads/` to prevent orphaned files from accumulating. It skips the default fallback image (`static/images/book.png`) since that's a project resource, not an uploaded file.
