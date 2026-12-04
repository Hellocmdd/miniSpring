package edu.course.demo.library;

/**
 * 学生借期策略：14 天。
 */
public class StudentBorrowPolicy implements BorrowPolicy {

    /**
     * 返回适用身份。
     *
     * @return {@link UserCategory#STUDENT}
     */
    @Override
    public UserCategory category() {
        return UserCategory.STUDENT;
    }

    /**
     * 返回学生借期。
     *
     * @return 14
     */
    @Override
    public int loanDays() {
        return UserCategory.STUDENT.loanDays();
    }
}
