import dao.SubjectDAO;
import model.Subject;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class App {

    static JProgressBar progressBar;
    static DefaultListModel<JCheckBox> taskModel = new DefaultListModel<>();
    static JList<JCheckBox> taskList = new JList<>(taskModel);
    static JList<Subject> subjectList;

    public static void main(String[] args) {

        JFrame frame = new JFrame("Semester Planner Dashboard");
        frame.setSize(700, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.setLocationRelativeTo(null);

        // ---------- LEFT PANEL (SUBJECTS) ----------
        DefaultListModel<Subject> subjectModel = new DefaultListModel<>();
        List<Subject> subjects = SubjectDAO.getAllSubjects();
        for (Subject s : subjects)
            subjectModel.addElement(s);

        subjectList = new JList<>(subjectModel);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(new JLabel("Subjects"), BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(subjectList), BorderLayout.CENTER);
        leftPanel.setPreferredSize(new Dimension(200, 0));

        // ---------- CENTER PANEL (TASKS) ----------
        JPanel taskPanel = new JPanel(new BorderLayout());

        taskList.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> value);

        // Checkbox click handler
        taskList.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int index = taskList.locationToIndex(e.getPoint());
                if (index >= 0) {
                    JCheckBox cb = taskModel.get(index);
                    cb.setSelected(!cb.isSelected());
                    taskList.repaint();

                    Subject selected = subjectList.getSelectedValue();
                    if (selected != null) {
                        model.Task t = dao.TaskDAO.getTasksBySubject(selected.getId()).get(index);
                        dao.TaskDAO.updateTaskStatus(t.getId(), cb.isSelected());
                        updateProgress(selected.getId());
                    }
                }
            }
        });

        // When subject selected → load tasks
        subjectList.addListSelectionListener(e -> {
            Subject selected = subjectList.getSelectedValue();
            if (selected != null) {
                loadTasks(selected);
            }
        });

        // Add Task Button
        JButton addTaskBtn = new JButton("Add Task");
        addTaskBtn.addActionListener(e -> {
            Subject selected = subjectList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(frame, "Select a subject first");
                return;
            }

            String taskTitle = JOptionPane.showInputDialog(frame, "Enter task name:");
            if (taskTitle != null && !taskTitle.trim().isEmpty()) {
                dao.TaskDAO.addTask(selected.getId(), taskTitle);
                loadTasks(selected); // refresh immediately
            }
        });

        JButton deleteBtn = new JButton("Delete Task");
        deleteBtn.addActionListener(e -> {

            Subject selectedSubject = subjectList.getSelectedValue();
            int index = taskList.getSelectedIndex();

            if (selectedSubject == null || index == -1) {
                JOptionPane.showMessageDialog(null, "Select a task first");
                return;
            }

            model.Task t = dao.TaskDAO
                    .getTasksBySubject(selectedSubject.getId())
                    .get(index);

            dao.TaskDAO.deleteTask(t.getId());

            loadTasks(selectedSubject);
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addTaskBtn);
        buttonPanel.add(deleteBtn);

        taskPanel.add(new JLabel("Tasks"), BorderLayout.NORTH);
        taskPanel.add(new JScrollPane(taskList), BorderLayout.CENTER);
        taskPanel.add(buttonPanel, BorderLayout.SOUTH);

        // ---------- BOTTOM PANEL (PROGRESS) ----------
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(300, 25));

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.add(new JLabel("Subject Progress: "));
        bottomPanel.add(progressBar);

        // ---------- ADD TO FRAME ----------
        frame.add(leftPanel, BorderLayout.WEST);
        frame.add(taskPanel, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    // Load tasks for selected subject
    static void loadTasks(Subject selected) {

        taskModel.clear();

        List<model.Task> tasks = dao.TaskDAO.getTasksBySubject(selected.getId());

        for (model.Task t : tasks) {
            JCheckBox cb = new JCheckBox(t.getTitle(), t.isDone());

            cb.addActionListener(ev -> {
                dao.TaskDAO.updateTaskStatus(t.getId(), cb.isSelected());
                updateProgress(selected.getId());
            });

            taskModel.addElement(cb);
        }

        updateProgress(selected.getId());
    }

    // Update progress bar
    static void updateProgress(int subjectId) {

        try (var con = db.DBConnection.getConnection()) {

            String totalSql = "SELECT COUNT(*) FROM tasks WHERE subject_id=?";
            String doneSql = "SELECT COUNT(*) FROM tasks WHERE subject_id=? AND status=1";

            var ps1 = con.prepareStatement(totalSql);
            var ps2 = con.prepareStatement(doneSql);

            ps1.setInt(1, subjectId);
            ps2.setInt(1, subjectId);

            var rs1 = ps1.executeQuery();
            var rs2 = ps2.executeQuery();

            rs1.next();
            rs2.next();

            int total = rs1.getInt(1);
            int done = rs2.getInt(1);

            int percent = total == 0 ? 0 : (done * 100) / total;

            progressBar.setValue(percent);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
