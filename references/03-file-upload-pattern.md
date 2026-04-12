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
                                                       |   return path     |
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
- `accept=".jpg,.jpeg,.png"` — browser-side hint (not enforced)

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
        String imagePath = ImageUtil.uploadImage(imagePart, getServletContext());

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
    public static String uploadImage(Part imagePart, ServletContext context) {
        // Validate filename
        // Validate extension (.jpg, .jpeg, .png)
        // Generate unique name with timestamp
        // Get deployment folder path
        // Create photos/ directory if needed
        // Write file to disk
        // Return relative path (e.g., "photos/2025-04-10T14-30-00_cat.jpg")
    }
}
```

## File Storage Location

Files are stored inside the deployment folder:

```
target/
  cargo/
    configurations/
      tomcat10x/
        webapps/
          learning-logs/
            photos/                 <- uploaded files go here
              2025-04-10T14-30_cat.jpg
            static/
              images/book.png       <- fallback image
```

**Important:** This is the deployment folder, not the source folder. Files here are deleted on `mvn clean`. Production apps use external storage (cloud bucket, dedicated uploads folder outside the app).

## Unique Filename Strategy

```java
String uniqueName = LocalDateTime.now().toString().replace(":", "-") + "_" + fileName;
// Result: "2025-04-10T14-30-00.123_cat.jpg"
```

Why? If two users upload files named `cat.jpg`, the timestamp prefix prevents name collisions.

## Displaying Uploaded Images

In the JSP, the stored path is relative to the app root:

```jsp
<img src="${pageContext.request.contextPath}/${entry.image}" alt="Entry photo" />
```

This resolves to something like:
```
/learning-logs/photos/2025-04-10T14-30-00_cat.jpg
```

## Database Storage

The database stores the **relative file path** as a VARCHAR string — not the actual image bytes:

```sql
INSERT INTO entries (title, text, image, ...) VALUES (?, ?, 'photos/2025-04-10_cat.jpg', ...)
```

No schema changes are needed. The `image` column previously stored a URL string; now it stores a file path string.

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
    <c:when test="${not empty entry.image}">
        <img src="${pageContext.request.contextPath}/${entry.image}" />
    </c:when>
    <c:otherwise>
        <img src="${pageContext.request.contextPath}/static/images/book.png" />
    </c:otherwise>
</c:choose>
```
