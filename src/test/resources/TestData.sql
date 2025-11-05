INSERT INTO PARENT (ID, NAME)
VALUES (1, 'John'),
       (2, 'Mary'),
       (3, 'Peter'),
       (4, 'Paula'),
       (5, 'Jane'),
       (6, 'Kate'),
       (7, 'Lisa'),
       (8, 'Jose');

INSERT INTO CHILD (ID, PARENT_ID, AGE)
VALUES (1, 1, 18),
       (2, 1, 20),
       (3, 2, 18),
       (4, 3, 19),
       (5, 4, 55),
       (6, 5, 18),
       (7, 6, 19),
       (8, 7, 17);