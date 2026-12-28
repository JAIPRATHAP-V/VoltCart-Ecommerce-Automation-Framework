USE ecommerce_test;
INSERT INTO users(name,email,password_hash) VALUES ('Demo User','demo@shop.test',SHA2('Demo@123',256));
INSERT INTO products VALUES (1,'Wireless Mouse',599,25),(2,'Mechanical Keyboard',2499,10),(3,'USB-C Hub',1299,8),(4,'HD Webcam',1799,0);
INSERT INTO orders(user_id,total) VALUES (1,3697);
INSERT INTO order_items VALUES (1,1,2,599),(1,2,1,2499);
