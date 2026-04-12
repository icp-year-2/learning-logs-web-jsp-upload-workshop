# Learning Logs — Week 9 File Upload Workshop

## Image Upload on Edit + Image Management

> **In the tutorial, you added image upload for ADD.** Users can now select and upload .jpg/.jpeg/.png files when creating new entries, and images display on entry cards. But editing an entry still uses the old text approach — and there's no way to see the current image or clean up old files. This workshop completes the image upload feature.

---

## The Problem

The tutorial added file upload to the ADD flow, but the EDIT flow is incomplete:

| What Works (from Tutorial) | What's Still Missing |
|---------------------------|---------------------|
| ImageUtil.uploadImage() validates and saves files | No way to delete old images when replacing |
| Add entry uploads image via Part API | Edit entry still uses getParameter("image") — broken! |
| Entry cards display uploaded images | No image preview when editing |
| File input with accept filter | File input has no styling |
| @MultipartConfig on EntryServlet | No JavaDoc documentation on ImageUtil |

**The edit form already has `enctype="multipart/form-data"` and `<input type="file">` from the tutorial**, so the form sends files correctly — but the servlet's edit handler still tries to read it as text with `getParameter("image")`, which returns null for file inputs.

---

## What's Already Done

Everything from the tutorial is provided complete:

| Category | Files | Status |
|----------|-------|--------|
| Image upload utility | `ImageUtil.java` with uploadImage() | Provided (from tutorial) |
| Multipart config | `EntryServlet.java` with @MultipartConfig | Provided (from tutorial) |
| Add entry upload | doPost "add" uses getPart + ImageUtil | Provided (from tutorial) |
| File input form | `entry-add-edit.jsp` with enctype + type="file" | Provided (from tutorial) |
| Image display | `entry-list.jsp` with c:choose for img/fallback | Provided (from tutorial) |
| Image CSS | `entry-list.css` with object-fit: cover | Provided (from tutorial) |
| All other features | Templates, flash messages, auth, CRUD | Provided |
| Reference files | 3 files on multipart config, Part API, upload pattern | Provided |

> **Study the tutorial's ADD handler** in EntryServlet.java to see how file upload works — then apply a similar pattern to the EDIT handler.

---

## What You'll Build

5 TODOs across 3 files — completing image upload for edit and adding documentation:

| # | File | What You'll Build |
|---|------|-------------------|
| 1 | `ImageUtil.java` | Add deleteImage() method to remove old files from external folder |
| 2 | `EntryServlet.java` | Handle image on edit: upload new + delete old, or keep existing |
| 3 | `entry-add-edit.jsp` | Add image preview showing current image when editing |
| 4 | `entry-add.css` | Style the image preview and file input |
| 5 | `ImageUtil.java` | Add JavaDoc comments (class-level + method-level) |

---

## Architecture

### Edit Image Flow

```
User clicks "Edit" on an entry
  -> doGet loads entry with existing image path
  -> entry-add-edit.jsp shows image preview (TODO 3)
  -> User may or may not select a new image
  -> Form submits to doPost "edit"

Case A: User uploads NEW image
  1. getPart("image") -> Part with file data
  2. ImageUtil.uploadImage() -> "2025-04-12_newcat.jpg"
  3. ImageUtil.deleteImage(existing.getImage()) -> removes old file
  4. entry.setImage("2025-04-12_newcat.jpg")

Case B: User does NOT upload a new image
  1. getPart("image") -> Part with empty filename
  2. ImageUtil.uploadImage() -> null (validation fails)
  3. Keep existing: imagePath = existing.getImage()
  4. entry.setImage(existing.getImage()) -> unchanged
```

### Image Preview (Edit Form)

```
entry-add-edit.jsp (when editing with existing image)
+------------------------------------------+
| Title:    [My Entry___________]          |
| Desc:     [Description________]          |
| Link:     [http://example.com_]          |
| Current:  [img] Upload a new image below |
|                 to replace, or leave     |
|                 empty to keep current.   |
| Image:    [Choose File] No file chosen   |
|              [Save]                      |
+------------------------------------------+
```

---

## Project Structure

```
learning-logs-web-jsp-upload-workshop/
+-- README.md
+-- pom.xml
+-- config/
|   +-- uploads.xml                      (Tomcat context mapping for external uploads folder)
+-- sql/
|   +-- learninglog.sql                     (schema -- unchanged)
|   +-- seed.sql                            (2 test users, 8 topics, 16 entries)
+-- references/
|   +-- 01-multipart-config.md             (@MultipartConfig annotation)
|   +-- 02-servlet-part-api.md             (Part interface methods)
|   +-- 03-file-upload-pattern.md          (complete upload flow)
+-- src/main/
    +-- java/com/learninglogs/
    |   +-- controller/
    |   |   +-- EntryServlet.java          <- TODO 2: handle image on edit
    |   |   +-- TopicServlet.java          (provided)
    |   |   +-- LoginServlet.java          (provided)
    |   |   +-- RegisterServlet.java       (provided)
    |   |   +-- LogoutServlet.java         (provided)
    |   |   +-- filter/
    |   |       +-- AuthenticationFilter.java (provided)
    |   +-- entity/
    |   |   +-- Topic.java                 (provided)
    |   |   +-- Entry.java                 (provided)
    |   |   +-- User.java                  (provided)
    |   +-- dao/
    |   |   +-- TopicDao.java              (provided)
    |   |   +-- TopicDaoImpl.java          (provided)
    |   |   +-- EntryDao.java              (provided)
    |   |   +-- EntryDaoImpl.java          (provided)
    |   |   +-- UserDao.java               (provided)
    |   |   +-- UserDaoImpl.java           (provided)
    |   +-- utils/
    |       +-- ImageUtil.java             <- TODO 1: deleteImage(), TODO 5: JavaDoc
    |       +-- SessionUtil.java           (provided)
    |       +-- CookieUtil.java            (provided)
    |       +-- DatabaseConnection.java    (provided)
    |       +-- ValidationUtil.java        (provided)
    |       +-- PasswordUtil.java          (provided)
    +-- webapp/
        +-- error404.jsp                   (provided)
        +-- static/
        |   +-- css/
        |   |   +-- entry-add.css          <- TODO 4: image preview + file input styles
        |   |   +-- entry-list.css         (provided -- with image styles from tutorial)
        |   |   +-- main.css               (provided)
        |   |   +-- topic-list.css         (provided)
        |   |   +-- topic-add.css          (provided)
        |   |   +-- auth.css               (provided)
        |   |   +-- error.css              (provided)
        |   +-- images/book.png            (fallback image)
        |   +-- js/.gitkeep
        +-- WEB-INF/
            +-- templates/                 (all provided)
            |   +-- head.jsp
            |   +-- header.jsp
            |   +-- nav.jsp
            |   +-- footer.html
            +-- views/
            |   +-- entry-add-edit.jsp     <- TODO 3: image preview when editing
            |   +-- entry-list.jsp         (provided -- with image display from tutorial)
            |   +-- topic-list.jsp         (provided)
            |   +-- topic-add-edit.jsp     (provided)
            |   +-- login.jsp              (provided)
            |   +-- register.jsp           (provided)
            +-- web.xml                    (provided)
```

---

## Test Users

| Username | Password | Topics | Use Case |
|----------|----------|--------|----------|
| `testuser` | `Test@123` | Python, Web Development, Data Science, Machine Learning, Cybersecurity | Main test user |
| `demouser` | `Test@123` | Java, Databases, Cloud Computing | Test isolation |

---

## Getting Started

### 1. Set Up the Database
Open phpMyAdmin (`http://localhost/phpmyadmin`) and run:
1. `sql/learninglog.sql` -- creates the schema
2. `sql/seed.sql` -- adds sample data (2 users + topics + entries)

### 2. Build and Run
```bash
mvn clean package cargo:run
```

### 3. Access the App
Open `http://localhost:9090/learning-logs/topic`

**Before completing the TODOs:** Adding entries with images works (from tutorial). Editing entries loses the image (edit handler still uses getParameter). No image preview on edit form. No JavaDoc on ImageUtil.

**After completing all TODOs:** Editing entries preserves or replaces images. Old images are cleaned up on replacement. Edit form shows current image preview. File input is styled cleanly. ImageUtil has full JavaDoc documentation.

---

## Test Cases

After completing all 5 TODOs, rebuild (`mvn clean package cargo:run`) and verify:

| # | Test | Expected Result |
|---|------|-----------------|
| 1 | Add entry with image | Works (from tutorial) — image uploads and displays |
| 2 | Edit entry WITHOUT uploading new image | Existing image is preserved (not lost or replaced with fallback) |
| 3 | Edit entry WITH a new image | New image uploads, old image deleted from ~/learning-logs-uploads/ |
| 4 | Edit entry that has default book.png | book.png is NOT deleted (it's the shared fallback) |
| 5 | Click Edit on entry with image | Preview section shows current image with help text |
| 6 | Click Edit on entry without image | No preview section shown (c:if hides it) |
| 7 | Click +New Entry | No preview section shown (no entry to preview) |
| 8 | Check file input styling | No double border — clean appearance |
| 9 | Check ~/learning-logs-uploads/ after replacing image | Old file gone, new file present |
| 10 | View ImageUtil.java source | Class has JavaDoc with @param, @return tags |
| 11 | Delete an entry | Entry deleted (image file remains — bonus: could add cleanup) |
| 12 | All other pages still work | Topics, login, register, search — no regressions |

---

## Troubleshooting

| Problem | Cause | Fix |
|---------|-------|-----|
| Port 9090 in use | Another app using the port | `mvn clean package cargo:run -Dcargo.servlet.port=9191` |
| Database connection error | MySQL not running | Start XAMPP MySQL |
| Edit loses image | Still using `getParameter("image")` | Replace with `getPart("image")` + ImageUtil (TODO 2) |
| Image preview not showing on edit | Missing c:if block in JSP | Add the preview section before file input (TODO 3) |
| Preview image stretched | Missing object-fit: cover | Add `.image-preview img` styles (TODO 4) |
| Old images not deleted | deleteImage() not implemented | Complete TODO 1 in ImageUtil |
| book.png disappears | deleteImage doesn't check for default | Add the book.png guard (included in TODO 1) |
| File input looks ugly with border | Default form-row styling | Add `input[type="file"]` override (TODO 4) |

*Informatics College Pokhara -- Java Programming By Sandesh Hamal*
