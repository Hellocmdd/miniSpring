package edu.course.demo.library;

/**
 * 教师借期策略：30 天。
 */
public class TeacherBorrowPolicy implements BorrowPolicy {

    /**
     * 返回适用身份。
     *
     * @return {@link UserCategory#TEACHER}
     */
    @Override
    public UserCategory category() {
        return UserCategory.TEACHER;
    }

    /**
     * 返回教师借期。
     *
     * @return 30
     */
    @Override
    public int loanDays() {
        return UserCategory.TEACHER.loanDays();
    }
}
