package com.school.models;

public class ClassSubject {
    private int id;
    private int classId;
    private String className;
    private String subjectName;
    private String teacherName;

    public int getClassId() {
        return classId;
    }

    public void setClassId(int classId) {
        this.classId = classId;
    }


    public ClassSubject(int id, int classId, String className, String subjectName, String teacherName) {
        this.id = id;
        this.classId = classId;
        this.className = className;
        this.subjectName = subjectName;
        this.teacherName = teacherName;
    }

    public int getId() { return id; }
    public int getclassId(){ return classId; }
    public String getClassName() { return className; }
    public String getSubjectName() { return subjectName; }
    public String getTeacherName() { return teacherName; }
}