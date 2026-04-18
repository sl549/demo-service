
-- -------------------------
-- LOCATIONS
-- -------------------------
INSERT INTO inmar.location (location_id, location_code, location_desc, created_by, created_dt)
VALUES
    (substring(gen_random_uuid()::text, 1, 20), 'Perimeter', 'Perimeter', 'SYSTEM', NOW()),
    (substring(gen_random_uuid()::text, 1, 20), 'Center',    'Center',    'SYSTEM', NOW());

-- -------------------------
-- DEPARTMENTS
-- -------------------------
INSERT INTO inmar.department (department_id, department_code, department_desc, l_id, created_by, created_dt)
SELECT substring(gen_random_uuid()::text, 1, 20), v.dept_code, v.dept_desc, l.l_id, 'SYSTEM', NOW()
FROM (VALUES
          ('Perimeter', 'Bakery',              'Bakery'),
          ('Perimeter', 'Deli and Foodservice', 'Deli and Foodservice'),
          ('Perimeter', 'Floral',              'Floral'),
          ('Perimeter', 'GM',                  'GM'),
          ('Perimeter', 'Seafood',             'Seafood'),
          ('Center',    'Frozen',              'Frozen'),
          ('Center',    'Grocery',             'Grocery'),
          ('Center',    'GM',                  'GM'),
          ('Center',    'Dairy',               'Dairy')
     ) AS v(loc_code, dept_code, dept_desc)
         JOIN inmar.location l ON l.location_code = v.loc_code;


-- -------------------------
-- CATEGORIES
-- -------------------------
INSERT INTO inmar.category (category_id, category_code, category_desc, d_id, created_by, created_dt)
SELECT substring(gen_random_uuid()::text, 1, 20), v.cat_code, v.cat_desc, d.d_id, 'SYSTEM', NOW()
FROM (VALUES
          ('Perimeter', 'Bakery',              'Bakery Bread',            'Bakery Bread'),
          ('Perimeter', 'Bakery',              'In Store Bakery',         'In Store Bakery'),
          ('Perimeter', 'Deli and Foodservice', 'Self Service Deli Cold',  'Self Service Deli Cold'),
          ('Perimeter', 'Deli and Foodservice', 'Service Deli',            'Service Deli'),
          ('Perimeter', 'Floral',              'Bouquets and Cut Flowers', 'Bouquets and Cut Flowers'),
          ('Perimeter', 'GM',                  'Housewares',               'Housewares'),
          ('Perimeter', 'Seafood',             'Frozen Shellfish',         'Frozen Shellfish'),
          ('Perimeter', 'Seafood',             'Other Seafood',            'Other Seafood'),
          ('Center',    'Frozen',              'Frozen Bake',              'Frozen Bake'),
          ('Center',    'Grocery',             'Crackers',                 'Crackers'),
          ('Center',    'GM',                  'Audio Video',              'Audio Video'),
          ('Center',    'Dairy',               'Cheese',                   'Cheese'),
          ('Center',    'Dairy',               'Cream or Creamer',         'Cream or Creamer'),
          ('Center',    'Dairy',               'Cultured',                 'Cultured')
     ) AS v(loc_code, dept_code, cat_code, cat_desc)
         JOIN inmar.location l   ON l.location_code   = v.loc_code
         JOIN inmar.department d ON d.department_code  = v.dept_code AND d.l_id = l.l_id;

-- -------------------------
-- SUB_CATEGORIES (each tied to a category via c_id)
-- Joined through location → department → category to get the correct c_id
-- -------------------------
INSERT INTO inmar.sub_category (subcategory_id, subcategory_code, subcategory_desc, c_id, created_by, created_dt)
SELECT substring(gen_random_uuid()::text, 1, 20), v.subcat_code, v.subcat_desc, c.c_id, 'SYSTEM', NOW()
FROM (VALUES
          ('Perimeter', 'Bakery',              'Bakery Bread',            'Bagels',                        'Bagels'),
          ('Perimeter', 'Bakery',              'Bakery Bread',            'Baking or Breading Products',   'Baking or Breading Products'),
          ('Perimeter', 'Bakery',              'Bakery Bread',            'English Muffins or Biscuits',   'English Muffins or Biscuits'),
          ('Perimeter', 'Bakery',              'Bakery Bread',            'Flatbreads',                    'Flatbreads'),
          ('Perimeter', 'Bakery',              'In Store Bakery',         'Breakfast Cake or Sweet Roll',  'Breakfast Cake or Sweet Roll'),
          ('Perimeter', 'Bakery',              'In Store Bakery',         'Cakes',                         'Cakes'),
          ('Perimeter', 'Bakery',              'In Store Bakery',         'Pies',                          'Pies'),
          ('Perimeter', 'Bakery',              'In Store Bakery',         'Seasonal',                      'Seasonal'),
          ('Perimeter', 'Deli and Foodservice', 'Self Service Deli Cold',  'Beverages',                     'Beverages'),
          ('Perimeter', 'Deli and Foodservice', 'Service Deli',            'All Other',                     'All Other'),
          ('Perimeter', 'Floral',              'Bouquets and Cut Flowers', 'Bouquets and Cut Flowers',      'Bouquets and Cut Flowers'),
          ('Perimeter', 'GM',                  'Housewares',               'Beeding',                       'Beeding'),
          ('Perimeter', 'Seafood',             'Frozen Shellfish',         'Frozen Shellfish',              'Frozen Shellfish'),
          ('Perimeter', 'Seafood',             'Other Seafood',            'All Other Seafood',             'All Other Seafood'),
          ('Perimeter', 'Seafood',             'Other Seafood',            'Prepared Seafood Entrees',      'Prepared Seafood Entrees'),
          ('Perimeter', 'Seafood',             'Other Seafood',            'Salads',                        'Salads'),
          ('Center',    'Frozen',              'Frozen Bake',              'Bread or Dough Products Frozen', 'Bread or Dough Products Frozen'),
          ('Center',    'Grocery',             'Crackers',                 'Rice Cakes',                    'Rice Cakes'),
          ('Center',    'GM',                  'Audio Video',              'Audio',                         'Audio'),
          ('Center',    'GM',                  'Audio Video',              'Video DVD',                     'Video DVD'),
          ('Center',    'Dairy',               'Cheese',                   'Cheese Sauce',                  'Cheese Sauce'),
          ('Center',    'Dairy',               'Cheese',                   'Specialty Cheese',              'Specialty Cheese'),
          ('Center',    'Dairy',               'Cream or Creamer',         'Dairy Alternative Creamer',     'Dairy Alternative Creamer'),
          ('Center',    'Dairy',               'Cream or Creamer',         'Whipping Creams',               'Whipping Creams'),
          ('Center',    'Dairy',               'Cultured',                 'Cottage Cheese',                'Cottage Cheese')
     ) AS v(loc_code, dept_code, cat_code, subcat_code, subcat_desc)
         JOIN inmar.location l    ON l.location_code   = v.loc_code
         JOIN inmar.department d  ON d.department_code  = v.dept_code AND d.l_id = l.l_id
         JOIN inmar.category c    ON c.category_code    = v.cat_code  AND c.d_id = d.d_id;

-- -------------------------
-- SKU DATA
-- Joined through the full chain to resolve all FKs
-- -------------------------
INSERT INTO inmar.sku (sku_id, sku_name, sku_desc, l_id, d_id, c_id, sc_id, created_by, created_dt)
SELECT v.id, v.name, v.name, l.l_id, d.d_id, c.c_id, sc.sc_id, 'SYSTEM', NOW()
FROM (VALUES
          (1,  'SKUDESC1',  'Perimeter', 'Bakery',              'Bakery Bread',            'Bagels'),
          (2,  'SKUDESC2',  'Perimeter', 'Deli and Foodservice', 'Self Service Deli Cold',  'Beverages'),
          (3,  'SKUDESC3',  'Perimeter', 'Floral',              'Bouquets and Cut Flowers', 'Bouquets and Cut Flowers'),
          (4,  'SKUDESC4',  'Perimeter', 'Deli and Foodservice', 'Service Deli',            'All Other'),
          (5,  'SKUDESC5',  'Center',    'Frozen',              'Frozen Bake',              'Bread or Dough Products Frozen'),
          (6,  'SKUDESC6',  'Center',    'Grocery',             'Crackers',                 'Rice Cakes'),
          (7,  'SKUDESC7',  'Center',    'GM',                  'Audio Video',              'Audio'),
          (8,  'SKUDESC8',  'Center',    'GM',                  'Audio Video',              'Video DVD'),
          (9,  'SKUDESC9',  'Perimeter', 'GM',                  'Housewares',               'Beeding'),
          (10, 'SKUDESC10', 'Perimeter', 'Seafood',             'Frozen Shellfish',         'Frozen Shellfish'),
          (11, 'SKUDESC11', 'Perimeter', 'Seafood',             'Other Seafood',            'All Other Seafood'),
          (12, 'SKUDESC12', 'Perimeter', 'Seafood',             'Other Seafood',            'Prepared Seafood Entrees'),
          (13, 'SKUDESC13', 'Perimeter', 'Seafood',             'Other Seafood',            'Salads'),
          (14, 'SKUDESC14', 'Perimeter', 'Bakery',              'Bakery Bread',             'Bagels'),
          (15, 'SKUDESC15', 'Perimeter', 'Deli and Foodservice', 'Self Service Deli Cold',  'Beverages'),
          (16, 'SKUDESC16', 'Perimeter', 'Floral',              'Bouquets and Cut Flowers', 'Bouquets and Cut Flowers'),
          (17, 'SKUDESC17', 'Perimeter', 'Deli and Foodservice', 'Service Deli',            'All Other'),
          (18, 'SKUDESC18', 'Center',    'Frozen',              'Frozen Bake',              'Bread or Dough Products Frozen'),

     ) AS v(id, name, loc, dept, cat, subcat)
         JOIN inmar.location l      ON l.location_code    = v.loc
         JOIN inmar.department d    ON d.department_code   = v.dept   AND d.l_id  = l.l_id
         JOIN inmar.category c      ON c.category_code     = v.cat    AND c.d_id  = d.d_id
         JOIN inmar.sub_category sc ON sc.subcategory_code  = v.subcat AND sc.c_id = c.c_id;




SELECT l.location_id, d.department_id, c.category_id, sc.subcategory_id,  s.* FROM inmar.sku s
                                                                                       JOIN inmar.location l       ON s.l_id  = l.l_id
                                                                                       JOIN inmar.department d     ON s.d_id  = d.d_id
                                                                                       JOIN inmar.category c       ON s.c_id  = c.c_id
                                                                                       JOIN inmar.sub_category sc  ON s.sc_id = sc.sc_id
WHERE l.location_code      = 'Perimeter'
  AND d.department_code    = 'Bakery'
  AND c.category_code      = 'Bakery Bread'
  AND sc.subcategory_code  = 'Bagels';
