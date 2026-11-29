INSERT IGNORE INTO statuses (id, label, color, sort_order) VALUES
(1, 'To-do 🔘', 'secondary', 1),
(2, 'In progress 🟡', 'warning', 2),
(3, 'Done ✅', 'success', 3),
(4, 'Blocked 🚫', 'danger', 4);

INSERT IGNORE INTO priorities (id, label, color) VALUES
(1, 'Lower 🔘', 'secondary'),
(2, 'Medium 🟡', 'warning'),
(3, 'High ✅', 'success');