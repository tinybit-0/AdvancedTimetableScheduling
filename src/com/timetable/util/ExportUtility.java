package com.timetable.util;

import com.timetable.dao.TimetableDAO;
import com.timetable.model.TimetableEntry;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.*;
import java.util.List;

public class ExportUtility {
    private static TimetableDAO timetableDAO = new TimetableDAO();
    
    public static void exportTimetableToCSV(Component parent, int semester, String academicYear) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Timetable to CSV");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV files (*.csv)", "csv"));
        fileChooser.setSelectedFile(new File("timetable_sem" + semester + "_" + academicYear.replace("-", "_") + ".csv"));
        
        if (fileChooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                List<TimetableEntry> entries = timetableDAO.getTimetableBySemester(semester, academicYear);
                
                // Write header
                writer.println("Schedule ID,Course Code,Course Name,Teacher,Classroom,Time Slot,Semester,Academic Year");
                
                // Write data
                for (TimetableEntry entry : entries) {
                    writer.printf("%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%d,\"%s\"%n",
                        entry.getScheduleId(),
                        entry.getCourseCode(),
                        entry.getCourseName(),
                        entry.getTeacherName(),
                        entry.getRoomName(),
                        entry.getSlotName(),
                        entry.getSemester(),
                        entry.getAcademicYear()
                    );
                }
                
                JOptionPane.showMessageDialog(parent, 
                    "Timetable exported successfully to:\n" + file.getAbsolutePath(),
                    "Export Successful", 
                    JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (Exception e) {
                JOptionPane.showMessageDialog(parent, 
                    "Export failed: " + e.getMessage(),
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public static void exportTimetableToHTML(Component parent, int semester, String academicYear) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Timetable to HTML");
        fileChooser.setFileFilter(new FileNameExtensionFilter("HTML files (*.html)", "html"));
        fileChooser.setSelectedFile(new File("timetable_sem" + semester + "_" + academicYear.replace("-", "_") + ".html"));
        
        if (fileChooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".html")) {
                file = new File(file.getAbsolutePath() + ".html");
            }
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                List<TimetableEntry> entries = timetableDAO.getTimetableBySemester(semester, academicYear);
                
                // Write HTML structure
                writer.println("<!DOCTYPE html>");
                writer.println("<html>");
                writer.println("<head>");
                writer.println("<title>Timetable - Semester " + semester + " (" + academicYear + ")</title>");
                writer.println("<style>");
                writer.println("body { font-family: Arial, sans-serif; margin: 20px; }");
                writer.println("table { border-collapse: collapse; width: 100%; }");
                writer.println("th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }");
                writer.println("th { background-color: #f2f2f2; font-weight: bold; }");
                writer.println("tr:nth-child(even) { background-color: #f9f9f9; }");
                writer.println("h1 { color: #333; text-align: center; }");
                writer.println("</style>");
                writer.println("</head>");
                writer.println("<body>");
                writer.println("<h1>Timetable - Semester " + semester + " (" + academicYear + ")</h1>");
                writer.println("<table>");
                writer.println("<tr><th>Course Code</th><th>Course Name</th><th>Teacher</th><th>Classroom</th><th>Time Slot</th></tr>");
                
                for (TimetableEntry entry : entries) {
                    writer.printf("<tr><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td></tr>%n",
                        entry.getCourseCode(),
                        entry.getCourseName(),
                        entry.getTeacherName(),
                        entry.getRoomName(),
                        entry.getSlotName()
                    );
                }
                
                writer.println("</table>");
                writer.println("<p><em>Generated on: " + java.time.LocalDateTime.now() + "</em></p>");
                writer.println("</body>");
                writer.println("</html>");
                
                JOptionPane.showMessageDialog(parent, 
                    "Timetable exported successfully to:\n" + file.getAbsolutePath(),
                    "Export Successful", 
                    JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (Exception e) {
                JOptionPane.showMessageDialog(parent, 
                    "Export failed: " + e.getMessage(),
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}