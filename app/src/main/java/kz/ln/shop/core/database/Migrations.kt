package kz.ln.shop.core.database


import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `favorites` (" +
                    "`productId` INTEGER NOT NULL, " +
                    "`title` TEXT NOT NULL, " +
                    "`price` REAL NOT NULL, " +
                    "`discountPercent` REAL NOT NULL, " +
                    "`rating` REAL NOT NULL, " +
                    "`thumbnailUrl` TEXT NOT NULL, " +
                    "`isInStock` INTEGER NOT NULL, " +
                    "`addedAt` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`productId`))"
        )
    }
}
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `products` (" +
                    "`id` INTEGER NOT NULL, " +
                    "`title` TEXT NOT NULL, " +
                    "`description` TEXT NOT NULL, " +
                    "`price` REAL NOT NULL, " +
                    "`discountPercent` REAL NOT NULL, " +
                    "`category` TEXT NOT NULL, " +
                    "`brand` TEXT, " +
                    "`rating` REAL NOT NULL, " +
                    "`thumbnailUrl` TEXT NOT NULL, " +
                    "`imageUrls` TEXT NOT NULL, " +
                    "`isInStock` INTEGER NOT NULL, " +
                    "`orderIndex` INTEGER NOT NULL, " +
                    "`cachedAt` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`id`))"
        )
    }
}
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `orders` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `fullName` TEXT NOT NULL, `phone` TEXT NOT NULL, `city` TEXT NOT NULL, `address` TEXT NOT NULL, `paymentMethod` TEXT NOT NULL, `total` REAL NOT NULL, `createdAt` INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE IF NOT EXISTS `order_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `orderId` INTEGER NOT NULL, `productId` INTEGER NOT NULL, `title` TEXT NOT NULL, `unitPrice` REAL NOT NULL, `thumbnailUrl` TEXT NOT NULL, `quantity` INTEGER NOT NULL, FOREIGN KEY(`orderId`) REFERENCES `orders`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_order_items_orderId` ON `order_items` (`orderId`)")
    }
}