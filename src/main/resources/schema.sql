-- Thêm cột description nếu chưa có
ALTER TABLE device_details ADD COLUMN description LONGTEXT DEFAULT NULL;
