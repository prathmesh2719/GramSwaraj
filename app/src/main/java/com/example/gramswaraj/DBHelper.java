package com.example.gramswaraj;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

Context context;
    public DBHelper(@Nullable Context context) {
        super(context,"GramswarajAppData.db", null, 1);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase DB) {
        // 1. Foreign Key support chalu kara
        DB.execSQL("PRAGMA foreign_keys = ON;");

        // 2. Users Table (Username UNIQUE kela ahe)
        DB.execSQL("CREATE TABLE users(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE, " +
                "role TEXT, password TEXT, email TEXT, mobile TEXT, " +
                "dist TEXT, tal TEXT, vill TEXT, " +
                "image BLOB)");

        // 3. NoticeData Table
        // Juna code kadhun ha nava taka:
        DB.execSQL("CREATE TABLE NoticeData(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "subject TEXT, " +    // FileName/Subject
                "path TEXT, " +       // PDF Path
                "uploadBy TEXT, " +   // Username
                "userRole TEXT, " +   // Admin ki Service Provider
                "dist TEXT, " +       // District
                "tal TEXT, " +        // Taluka
                "vill TEXT, " +       // Village
                "status INTEGER)");   // 1 (Legal) kiva 2 (Illegal)
        // 4. ComplaintData Table
        DB.execSQL("CREATE TABLE ComplaintData(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "subject TEXT, path TEXT, uploadBy TEXT, " +
                "Dist TEXT, Tal TEXT, Vill TEXT, userRole TEXT)");

        // 5. Appointments Table (Users shi linked)
        DB.execSQL("CREATE TABLE appointments(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "citizen_name TEXT, " +
                "mobile TEXT, village TEXT, category TEXT, service TEXT, " +
                "date TEXT, time_slot TEXT, notes TEXT, status TEXT, " +
                "FOREIGN KEY(citizen_name) REFERENCES users(username))");

        String CREATE_CERTIFICATES_TABLE = "CREATE TABLE certificates ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_name TEXT, "
                + "provider_id TEXT, "
                + "service_type TEXT, "
                + "full_name TEXT, "
                + "village TEXT, "
                + "taluka TEXT, "
                + "district TEXT, "
                + "status TEXT, "
                + "applied_at TEXT,"+
                "rejection_reason TEXT)"; // इथे नवीन कॉलम ॲड केला
// 2. Documents Table Query (Foreign Key reference logic)
        String CREATE_DOCUMENTS_TABLE = "CREATE TABLE documents ("
                + "doc_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "app_ref_id INTEGER, " // Master table cha ID ithe yeil
                + "doc_name TEXT, "      // Aadhar, Birth Proof, etc.
                + "file_path TEXT)";     // Image cha path
        DB.execSQL(CREATE_CERTIFICATES_TABLE);
        DB.execSQL(CREATE_DOCUMENTS_TABLE);
        DB.execSQL("CREATE TABLE approvedCertificates (" +
                "approved_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "app_id TEXT, " + // मूळ अर्जाचा ID
                "applicant_name TEXT, " +
                "certificate_type TEXT, " +
                "pdf_path TEXT, " + // तयार झालेल्या PDF चं नाव/पाथ
                "approved_by TEXT, " + // सर्विस प्रोवाइडरचं नाव
                "approval_date TEXT,"+
                 "rejection_reason TEXT)");

        DB.execSQL(
                "CREATE TABLE IF NOT EXISTS post (" +
                        "post_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "postby TEXT, " +
                        "content TEXT, " +
                        "image BLOB, " +
                        "status TEXT, " +
                        "FOREIGN KEY(postby) REFERENCES users(username) ON DELETE CASCADE" +
                        ");");
        DB.execSQL(
                "CREATE TABLE IF NOT EXISTS postLikes (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "postId INTEGER, " +
                        "likedBy TEXT, " +
                        "FOREIGN KEY(postId) REFERENCES post(post_id) ON DELETE CASCADE" +
                        ");"
        );
        DB.execSQL(
                "CREATE TABLE IF NOT EXISTS postComments (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "postId INTEGER, " +
                        "commentedBy TEXT, " +
                        "comment TEXT, " +
                        "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                        "FOREIGN KEY(postId) REFERENCES post(post_id) ON DELETE CASCADE" +
                        ");"
        );

    }
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
       // {
//            if (oldVersion < 4) {
//                try {
//                    db.execSQL(
//                            "CREATE TABLE IF NOT EXISTS post (" +
//                                    "post_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
//                                    "postby TEXT, " +
//                                    "content TEXT, " +
//                                    "image BLOB, " +
//                                    "status TEXT, " +
//                                    "FOREIGN KEY(postby) REFERENCES users(username) ON DELETE CASCADE" +
//                                    ");"
//                    );
//                } catch (Exception e) {
//                    Log.e("DB_UPGRADE", "post table already exists");
//                }
//            }
//
//            if (oldVersion < 4) {
//                try {
//                    // Create postLikes table
//                    db.execSQL(
//                            "CREATE TABLE IF NOT EXISTS postLikes (" +
//                                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
//                                    "postId INTEGER, " +
//                                    "likedBy TEXT, " +
//                                    "FOREIGN KEY(postId) REFERENCES post(post_id) ON DELETE CASCADE" +
//                                    ");"
//                    );
//
//                    // Create postComments table
//                    db.execSQL(
//                            "CREATE TABLE IF NOT EXISTS postComments (" +
//                                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
//                                    "postId INTEGER, " +
//                                    "commentedBy TEXT, " +
//                                    "comment TEXT, " +
//                                    "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP, " +
//                                    "FOREIGN KEY(postId) REFERENCES post(post_id) ON DELETE CASCADE" +
//                                    ");"
//                    );
//
//                } catch (Exception e) {
//                    Log.e("DB_UPGRADE", "Error creating postLikes or postComments: " + e.getMessage());
//                }
//            }
//        }
       // }
    }

    public Cursor getDraftPosts(String username) {
        return getReadableDatabase().rawQuery(
                "SELECT post_id, content, image FROM post WHERE postby=? AND status='DRAFT' ORDER BY post_id DESC",
                new String[]{username}
        );
    }
    private byte[] uriToBytes(Uri uri) {
        try {
            // 1. Uri madhun InputStream ughadne
            InputStream is = context.getContentResolver().openInputStream(uri);

            // 2. Stream la Bitmap madhe convert karne
            Bitmap bitmap = BitmapFactory.decodeStream(is);
            if (bitmap == null) return null;

            // 3. Compression logic
            ByteArrayOutputStream stream = new ByteArrayOutputStream();

            // JPEG format vapra aani quality 40-50 theva (best for SQLite)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, stream);

            byte[] byteArray = stream.toByteArray();

            is.close();
            stream.close();

            Log.d("DB_SUCCESS", "Image size: " + (byteArray.length / 1024) + " KB");
            return byteArray;

        } catch (Exception e) {
            Log.e("DB_ERROR", "Error: " + e.getMessage());
            return null;
        }
    }

    public boolean likePost(int postId, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("postId", postId);
        cv.put("likedBy", username);
        long result = db.insert("postLikes", null, cv);
        return result != -1;
    }

    public boolean unlikePost(int postId, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("postLikes", "postId=? AND likedBy=?", new String[]{String.valueOf(postId), username}) > 0;
    }
    public boolean deletePost(int postId) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                "post",
                "post_id=?",
                new String[]{String.valueOf(postId)}
        );

        return result > 0;
    }
    public boolean addComment(int postId, String commentedBy, String comment) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("postId", postId);
        cv.put("commentedBy", commentedBy);
        cv.put("comment", comment);
        long result = db.insert("postComments", null, cv);
        return result != -1;
    }
    public Cursor getComments(int postId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT postId, commentedBy, comment, timestamp FROM postComments WHERE postId=? ORDER BY timestamp ASC",
                new String[]{String.valueOf(postId)}
        );
    }
    public void updatePost(int postId, String content, Uri imageUri) {

        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("content", content);

        if (imageUri != null) {
            try {
                byte[] img = ImageUtils.uriToBytes(context, imageUri);
                cv.put("image", img);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        db.update("post", cv, "post_id=?", new String[]{String.valueOf(postId)});
    }
    public boolean updatePostStatus(int postId, String status) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", status);

        int result = db.update(
                "post",
                cv,
                "post_id=?",
                new String[]{String.valueOf(postId)}
        );

        return result > 0;
    }
    // Likes
    public boolean isPostLiked(int postId, String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT 1 FROM postLikes WHERE postId=? AND likedBy=?",
                new String[]{String.valueOf(postId), username}
        );
        boolean liked = cursor.getCount() > 0;
        cursor.close();
        return liked;
    }
    public int getLikesCount(int postId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM postLikes WHERE postId=?", new String[]{String.valueOf(postId)});
        int count = 0;
        if(cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }
    public boolean insertPost(String postBy, String content, Uri imageUri, String status) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put("postby", postBy);
        cv.put("content", content);
        cv.put("status", status);

        if (imageUri != null) {
            cv.put("image", uriToBytes(imageUri));
        }

        long result = db.insert("post", null, cv);
        return result != -1;
    }
    public boolean insertuser(String username, String role, String password, String email, String mobile, String dist, String tal, String vill) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put("username", username);
        cv.put("role", role);
        cv.put("password", password);
        cv.put("email", email);
        cv.put("mobile", mobile);
        cv.put("dist", dist);
        cv.put("tal", tal);
        cv.put("vill", vill);

        // महत्त्वाचा बदल: तुमच्या टेबलमध्ये 'image' नावाचा कॉलम आहे, म्हणून इथे null पाठवणे गरजेचे आहे.
        cv.put("image", (byte[]) null);

        try {
            long result = db.insert("users", null, cv);
            Log.d("DB_CHECK", "Insert Result: " + result); // हा लॉग चेक करा
            return result != -1;
        } catch (Exception e) {
            Log.e("DB_ERROR", "Error inserting user: " + e.getMessage());
            return false;
        } finally {
            // db.close(); // टीप: जर तुम्ही वारंवार ऑपरेशन्स करत असाल तर db.close() टाळा किंवा जपून वापरा.
        }
    }
    public boolean checkExitsUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT 1 FROM users WHERE username = ?", new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }
    //    User cha sarva data ghenyasathi (Vishesh karun mobile number sathi)
    public Cursor fetchUserData(String username){
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM users WHERE username = ?", new String[]{username});
    }
    //    2. Nava password update karnyasathi
    public boolean updatePassword(String username, String newPassword){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("password", newPassword);
        int result = db.update("users", cv, "username = ?", new String[]{username});
        return result > 0;
    }
    // Username द्वारे dist, tal, vill fetch करणारा method
    public Cursor getUserLocation(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            // Query madhe column names (dist, tal, vill) tujhya Users table sarkhech asave
            cursor = db.rawQuery("SELECT dist, tal, vill FROM users WHERE username = ?", new String[]{username});
        } catch (Exception e) {
            e.printStackTrace();
        }
        return cursor;
    }

    public String getLogin(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT role FROM users WHERE username = ? AND password = ?", new String[]{username, password});

        String role = null;
        if (cursor.moveToFirst()) {
            role = cursor.getString(0);
        }
        cursor.close();
        return role;
    }

    public void deleteUser(String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("users", "username=?", new String[]{username});
        db.close();
    }
    public boolean saveNotice(String fileName, String path, String uploadBy, String UserRole,
                              String dist, String tal, String vill, int status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put("subject", fileName);
        cv.put("path", path);
        cv.put("uploadBy", uploadBy);

        // YETHE BADAL KARA: .toLowerCase() vapra
        cv.put("userRole", UserRole != null ? UserRole.toLowerCase().trim() : "");

        cv.put("dist", dist);
        cv.put("tal", tal);
        cv.put("vill", vill);
        cv.put("status", status);

        long result = db.insert("NoticeData", null, cv);
        db.close();

        return result != -1;
    }
    public void deleteNotice(String subject) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("NoticeData", "subject=?", new String[]{subject});
        db.close();
    }

    boolean saveComplaits(String fileName,String path,String uploadBy,String dist,String tal,String vill,String UserRole) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("subject",fileName);
        cv.put("uploadBy",uploadBy);
        cv.put("path",path);
        cv.put("Dist",dist);
        cv.put("Tal",tal);
        cv.put("Vill",vill);
        cv.put("userRole",UserRole);
        long result =db.insert("ComplaintData",null,cv);
        db.close();
        return  result != -1;
    }
    public void deleteComplaint(String subject) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("ComplaintData", "subject=?", new String[]{subject});
        db.close();
    }
    public Cursor getComplaintsByLocation(String dist, String tal, String vill) {
        SQLiteDatabase db = this.getReadableDatabase();

        // The selection criteria
        String selection = "Dist = ? AND Tal = ? AND Vill = ?";

        // The values to replace the '?' marks
        String[] selectionArgs = {dist, tal, vill};

        // Execute query: SELECT * FROM ComplaintData WHERE Dist = ? AND Tal = ? AND Vill = ?
        return db.query(
                "ComplaintData",   // Table name
                null,               // Columns (null fetches all columns)
                selection,          // WHERE clause
                selectionArgs,      // Values for WHERE clause
                null,               // Group by
                null,               // Filter by row groups
                null                // Sort order
        );
    }

    //Appointments
    public boolean insertAppointment(
            String name,
            String mobile,
            String village,
            String category,
            String service,
            String date,
            String timeSlot,
            String notes
    ) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put("citizen_name", name);
        cv.put("mobile", mobile);
        cv.put("village", village);
        cv.put("category", category);
        cv.put("service", service);
        cv.put("date", date);
        cv.put("time_slot", timeSlot);
        cv.put("notes", notes);
        cv.put("status", "Pending");


        long result = db.insert("appointments", null, cv);
        return result != -1;
    }

    public List<String> getBookedSlots(String date, String village) { // Ithe 'village' add kela ahe
        List<String> slots = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query madhe 'village = ?' ha filter lavla ahe
        Cursor c = db.rawQuery(
                "SELECT time_slot FROM appointments WHERE date=? AND village=? AND status IN ('Pending','Approved')",
                new String[]{date, village}
        );

        if (c != null) {
            while (c.moveToNext()) {
                slots.add(c.getString(c.getColumnIndexOrThrow("time_slot")));
            }
            c.close();
        }
        return slots;
    }
    public boolean updateAppointmentStatus(int id, String status){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", status);
        int res = db.update("appointments", cv, "id=?", new String[]{String.valueOf(id)});
        return res > 0;
    }
    public Cursor getUserData(String username) {
        SQLiteDatabase DB = this.getReadableDatabase();
        // Query: Users table madhun sarva data dya jithe username match hoto
        Cursor cursor = DB.rawQuery("SELECT * FROM users WHERE username = ?", new String[]{username});
        return cursor;
    }
    public Cursor getAppointmentsByLocation(String dist, String tal, String vill) {
        SQLiteDatabase DB = this.getReadableDatabase();

        // 1. Join Query madhe 'a.status = Pending' hi condition add keli aahe
        String query = "SELECT a.*, u.mobile FROM appointments a " +
                "JOIN users u ON a.citizen_name = u.username " +
                "WHERE u.dist = ? AND u.tal = ? AND u.vill = ? AND a.status = 'Pending'";
        // 2. Query run kara
        Cursor cursor = DB.rawQuery(query, new String[]{dist, tal, vill});
        return cursor;
    }
    public Cursor getCitizenAppointments(String username) {
        SQLiteDatabase DB = this.getReadableDatabase();
        // Fakt ya username sathi records shodha
        return DB.rawQuery("SELECT * FROM appointments WHERE citizen_name = ?", new String[]{username});
    }
    // 1. Sagle Approved Appointments (Location nusar)
    public Cursor getApprovedAppointments(String dist, String tal, String vill) {
        SQLiteDatabase DB = this.getReadableDatabase();

        // Safety check: Jar parameters null astil tar empty cursor pathva
        if (dist == null || tal == null || vill == null) {
            return DB.rawQuery("SELECT * FROM appointments WHERE id = -1", null);
        }

        String query = "SELECT a.* FROM appointments a " +
                "JOIN users u ON a.citizen_name = u.username " +
                "WHERE u.dist = ? AND u.tal = ? AND u.vill = ? AND a.status = 'Approved'";

        return DB.rawQuery(query, new String[]{dist, tal, vill});
    }

    // 2. Tarikhe nusar Filtered Approved Appointments
    public Cursor getApprovedAppointmentsByDate(String dist, String tal, String vill, String selectedDate) {
        SQLiteDatabase DB = this.getReadableDatabase();

        // Safety check: SelectedDate null asel tar crash hovu naye
        if (dist == null || tal == null || vill == null || selectedDate == null) {
            return DB.rawQuery("SELECT * FROM appointments WHERE id = -1", null);
        }

        String query = "SELECT a.* FROM appointments a " +
                "JOIN users u ON a.citizen_name = u.username " +
                "WHERE u.dist = ? AND u.tal = ? AND u.vill = ? AND a.status = 'Approved' AND a.date = ?";

        return DB.rawQuery(query, new String[]{dist, tal, vill, selectedDate});
    }
    public Cursor getUserProfile(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        // SELECT * केल्यामुळे आता 'image' कॉलम सुद्धा मिळेल
        return db.rawQuery("SELECT * FROM users WHERE username = ?", new String[]{username});
    }
    public boolean updateProfileImage(String username, byte[] image) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("image", image); // byte array स्वरूपात इमेज स्टोअर होते

        long result = db.update("users", cv, "username = ?", new String[]{username});
        return result != -1;
    }
    public boolean updateUserData(String originalUser, String newUser, String email, String mobile, byte[] image) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        if (!originalUser.equals(newUser)) {
            cv.put("username", newUser);
        }
        cv.put("email", email);
        cv.put("mobile", mobile);

        // इमेज नल नसेल तरच ती ContentValues मध्ये टाका
        if (image != null) {
            cv.put("image", image);
        }

        int result = db.update("users", cv, "username = ?", new String[]{originalUser});
        return result > 0;
    }
    public byte[] getUserImage(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT image FROM users WHERE username = ?", new String[]{username});
        if (cursor.moveToFirst()) {
            byte[] image = cursor.getBlob(0);
            cursor.close();
            return image;
        }
        cursor.close();
        return null;
    }

}