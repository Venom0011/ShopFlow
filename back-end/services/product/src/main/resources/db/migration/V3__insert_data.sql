INSERT INTO category (id, name, description) VALUES
(1, 'Electronics', 'Electronic items and gadgets'),
(2, 'Clothing', 'Men and Women clothing'),
(3, 'Books', 'Books and educational materials'),
(4, 'Home Appliances', 'Home utility and appliances'),
(5, 'Sports', 'Sports and outdoor equipment');


INSERT INTO product (id, name, description, available_quantity, price, category_id) VALUES
(1, 'Smartphone', 'Android-based smartphone', 50, 599.99, 1),
(2, 'Laptop', 'Gaming laptop with RTX GPU', 20, 1299.49, 1),
(3, 'Bluetooth Speaker', 'Portable wireless speaker', 100, 89.99, 1),

(4, 'T-Shirt', 'Cotton casual t-shirt', 200, 19.99, 2),
(5, 'Jeans', 'Slim-fit denim jeans', 120, 49.99, 2),
(6, 'Jacket', 'Winter wear jacket', 80, 79.99, 2),

(7, 'Programming Book', 'Java Spring Boot guidebook', 40, 39.99, 3),
(8, 'Notebook', 'Hardcover ruled notebook', 300, 4.99, 3),
(9, 'Story Book', 'Children illustrated storybook', 150, 14.99, 3),

(10, 'Microwave Oven', '700W manual microwave oven', 25, 129.99, 4),
(11, 'Vacuum Cleaner', 'Bagless vacuum cleaner', 30, 159.49, 4),
(12, 'Air Purifier', 'HEPA air purification system', 15, 229.79, 4),

(13, 'Football', 'Professional football size 5', 100, 24.99, 5),
(14, 'Badminton Racket', 'Lightweight racket', 60, 34.99, 5),
(15, 'Yoga Mat', 'Non-slip yoga mat 6mm', 150, 19.99, 5);

SELECT setval('category_seq', 100, true);
SELECT setval('product_seq', 200, true);
