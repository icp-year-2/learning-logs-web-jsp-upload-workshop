# Servlet Part API

## Overview

The `jakarta.servlet.http.Part` interface represents a single part (field or file) in a `multipart/form-data` request. When a form submits a file, the servlet accesses it via `request.getPart("fieldName")`.

## Getting a Part

```java
// In a servlet's doPost method:
Part imagePart = request.getPart("image");
```

The `"image"` string must match the `name` attribute of the `<input>` in the HTML form:

```html
<input type="file" name="image" />
```

## Key Methods

| Method | Returns | Description |
|--------|---------|-------------|
| `getSubmittedFileName()` | `String` | Original filename from the user's computer (e.g., `"cat.jpg"`) |
| `getContentType()` | `String` | MIME type (e.g., `"image/jpeg"`, `"image/png"`) |
| `getSize()` | `long` | File size in bytes |
| `getInputStream()` | `InputStream` | Raw bytes of the uploaded file |
| `write(String fileName)` | `void` | Writes the file to disk at the given path |

## Common Pattern: Validate and Save

```java
// 1. Get the uploaded file
Part imagePart = request.getPart("image");

// 2. Check if a file was actually submitted
String fileName = imagePart.getSubmittedFileName();
if (fileName == null || fileName.isEmpty()) {
    // No file was selected — handle gracefully
    return null;
}

// 3. Validate the file extension
String extension = fileName.substring(fileName.lastIndexOf(".")).toLowerCase();
if (!extension.equals(".jpg") && !extension.equals(".jpeg") && !extension.equals(".png")) {
    return null;
}

// 4. Write the file to a specific location
imagePart.write("/path/to/save/" + fileName);
```

## Part vs Parameter

| Method | Use Case | Returns |
|--------|----------|---------|
| `request.getParameter("title")` | Text fields (`<input type="text">`) | `String` |
| `request.getPart("image")` | File fields (`<input type="file">`) | `Part` object |

When a form uses `enctype="multipart/form-data"`, **text fields still work** with `getParameter()`. Only file fields require `getPart()`.

## Empty File Submission

If the user submits the form without selecting a file:
- `getPart("image")` still returns a `Part` object (not null)
- `getSubmittedFileName()` returns an empty string `""`
- `getSize()` returns `0`

Always check `getSubmittedFileName()` before processing.
