package com.example.musicmarketplaceapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "MusicMarketplace.db";
    private static final int DB_VERSION = 8; // bump after schema updates

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("PRAGMA foreign_keys=ON;");

        // USERS
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "username TEXT NOT NULL UNIQUE," +
                "email TEXT NOT NULL UNIQUE," +
                "password TEXT NOT NULL," +
                "role TEXT NOT NULL)");

        // LISTINGS (with category) — cascade on user
        db.execSQL("CREATE TABLE listings (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT NOT NULL," +
                "description TEXT," +
                "price REAL," +
                "imageUri TEXT," +
                "category TEXT," +
                "dateTime TEXT DEFAULT CURRENT_TIMESTAMP," +
                "userId INTEGER," +
                "FOREIGN KEY(userId) REFERENCES users(id) ON DELETE CASCADE)");

        // CART — cascade on both
        db.execSQL("CREATE TABLE Cart (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "userId INTEGER," +
                "listingId INTEGER," +
                "FOREIGN KEY(userId) REFERENCES users(id) ON DELETE CASCADE," +
                "FOREIGN KEY(listingId) REFERENCES listings(id) ON DELETE CASCADE)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS Cart");
        db.execSQL("DROP TABLE IF EXISTS listings");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    // =========================
    // USERS
    // =========================

    public boolean registerUser(String name, String username, String email, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT 1 FROM users WHERE username=? OR email=?",
                new String[]{username, email});
        if (cursor.moveToFirst()) {
            cursor.close();
            db.close();
            return false;
        }
        cursor.close();

        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("username", username);
        v.put("email", email);
        v.put("password", password);
        v.put("role", role);
        long res = db.insert("users", null, v);
        db.close();
        return res != -1;
    }

    public User authenticate(String userOrEmail, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM users WHERE (username=? OR email=?) AND password=?",
                new String[]{userOrEmail, userOrEmail, password});
        User u = null;
        if (c.moveToFirst()) {
            u = new User(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("name")),
                    c.getString(c.getColumnIndexOrThrow("username")),
                    c.getString(c.getColumnIndexOrThrow("email")),
                    c.getString(c.getColumnIndexOrThrow("role"))
            );
        }
        c.close();
        db.close();
        return u;
    }

    public User getUserById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM users WHERE id=?", new String[]{String.valueOf(id)});
        User u = null;
        if (c.moveToFirst()) {
            u = new User(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("name")),
                    c.getString(c.getColumnIndexOrThrow("username")),
                    c.getString(c.getColumnIndexOrThrow("email")),
                    c.getString(c.getColumnIndexOrThrow("role"))
            );
        }
        c.close();
        db.close();
        return u;
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM users", null);
        if (c.moveToFirst()) {
            do {
                list.add(new User(
                        c.getInt(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("name")),
                        c.getString(c.getColumnIndexOrThrow("username")),
                        c.getString(c.getColumnIndexOrThrow("email")),
                        c.getString(c.getColumnIndexOrThrow("role"))
                ));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }

    public void deleteUser(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("users", "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public boolean updateUserName(int userId, String newName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", newName);
        int rows = db.update("users", cv, "id=?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public boolean updateUsername(int userId, String newUsername) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("username", newUsername);
        int rows = db.update("users", cv, "id=?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public boolean updatePassword(int userId, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("password", newPassword);
        int rows = db.update("users", cv, "id=?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public boolean usernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM users WHERE username = ?", new String[]{username});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    // =========================
    // LISTINGS
    // =========================

    public boolean addListing(int userId, String title, String description, double price, String imageUri, String category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("userId", userId);
        v.put("title", title);
        v.put("description", description);
        v.put("price", price);
        v.put("imageUri", imageUri);
        v.put("category", category);
        long res = db.insert("listings", null, v);
        db.close();
        return res != -1;
    }

    // 🔹 Update listing (now includes category)
    public boolean updateListing(int id, String title, String description, double price, String imageUri, String category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("description", description);
        values.put("price", price);
        values.put("imageUri", imageUri);
        values.put("category", category);
        int result = db.update("listings", values, "id=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public void deleteListing(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("listings", "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public List<Listing> getAllListings() {
        List<Listing> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM listings", null);
        if (c.moveToFirst()) {
            do {
                list.add(new Listing(
                        c.getInt(c.getColumnIndexOrThrow("id")),
                        c.getInt(c.getColumnIndexOrThrow("userId")),
                        c.getString(c.getColumnIndexOrThrow("title")),
                        c.getString(c.getColumnIndexOrThrow("description")),
                        c.getDouble(c.getColumnIndexOrThrow("price")),
                        c.getString(c.getColumnIndexOrThrow("imageUri")),
                        c.getString(c.getColumnIndexOrThrow("dateTime")),
                        c.getString(c.getColumnIndexOrThrow("category"))
                ));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }

    public Listing getListingById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM listings WHERE id=?",
                new String[]{String.valueOf(id)});
        Listing l = null;
        if (c.moveToFirst()) {
            l = new Listing(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getInt(c.getColumnIndexOrThrow("userId")),
                    c.getString(c.getColumnIndexOrThrow("title")),
                    c.getString(c.getColumnIndexOrThrow("description")),
                    c.getDouble(c.getColumnIndexOrThrow("price")),
                    c.getString(c.getColumnIndexOrThrow("imageUri")),
                    c.getString(c.getColumnIndexOrThrow("dateTime")),
                    c.getString(c.getColumnIndexOrThrow("category"))
            );
        }
        c.close();
        db.close();
        return l;
    }

    public List<Listing> getListingsByUserId(int userId) {
        List<Listing> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM listings WHERE userId=?",
                new String[]{String.valueOf(userId)});
        if (c.moveToFirst()) {
            do {
                list.add(new Listing(
                        c.getInt(c.getColumnIndexOrThrow("id")),
                        c.getInt(c.getColumnIndexOrThrow("userId")),
                        c.getString(c.getColumnIndexOrThrow("title")),
                        c.getString(c.getColumnIndexOrThrow("description")),
                        c.getDouble(c.getColumnIndexOrThrow("price")),
                        c.getString(c.getColumnIndexOrThrow("imageUri")),
                        c.getString(c.getColumnIndexOrThrow("dateTime")),
                        c.getString(c.getColumnIndexOrThrow("category"))
                ));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }

    // =========================
    // CART
    // =========================

    public boolean addToCart(int userId, int listingId) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor check = db.rawQuery("SELECT 1 FROM Cart WHERE userId=? AND listingId=?",
                new String[]{String.valueOf(userId), String.valueOf(listingId)});
        if (check.moveToFirst()) {
            check.close();
            db.close();
            return false;
        }
        check.close();

        ContentValues v = new ContentValues();
        v.put("userId", userId);
        v.put("listingId", listingId);
        long res = db.insert("Cart", null, v);
        db.close();
        return res != -1;
    }

    public List<Listing> getCartItems(int userId) {
        List<Listing> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT l.* FROM listings l " +
                        "INNER JOIN Cart c ON l.id = c.listingId " +
                        "WHERE c.userId = ?",
                new String[]{String.valueOf(userId)}
        );
        if (c.moveToFirst()) {
            do {
                list.add(new Listing(
                        c.getInt(c.getColumnIndexOrThrow("id")),
                        c.getInt(c.getColumnIndexOrThrow("userId")),
                        c.getString(c.getColumnIndexOrThrow("title")),
                        c.getString(c.getColumnIndexOrThrow("description")),
                        c.getDouble(c.getColumnIndexOrThrow("price")),
                        c.getString(c.getColumnIndexOrThrow("imageUri")),
                        c.getString(c.getColumnIndexOrThrow("dateTime")),
                        c.getString(c.getColumnIndexOrThrow("category"))
                ));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }

    public void removeFromCart(int userId, int listingId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("Cart", "userId=? AND listingId=?",
                new String[]{String.valueOf(userId), String.valueOf(listingId)});
        db.close();
    }

    public void clearCart(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("Cart", "userId=?", new String[]{String.valueOf(userId)});
        db.close();
    }
}
