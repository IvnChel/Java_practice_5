import java.time.Year;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Практика 5: абстрактный базовый класс Employer + три наследника,
 * обработка через общий тип (List&lt;Employer&gt;) и Comparable&lt;Employer&gt; для сортировки.
 * Естественный порядок сотрудников — по размеру премии (от большей к меньшей),
 * при равной премии — по ФИО.
 */
public class Task1 {

    /** Абстрактный сотрудник: общие данные и общая часть расчёта премии. */
    static abstract class Employer implements Comparable<Employer> {
        private final String fullName;
        private final double salary;
        private final int hireYear;
        private final String education;

        protected Employer(String fullName, double salary, int hireYear, String education) {
            if (fullName == null || fullName.isBlank()) {
                throw new IllegalArgumentException("ФИО не может быть пустым");
            }
            if (salary < 0) {
                throw new IllegalArgumentException("Зарплата не может быть отрицательной");
            }
            if (hireYear < 1950 || hireYear > Year.now().getValue()) {
                throw new IllegalArgumentException("Неверный год трудоустройства");
            }
            this.fullName = fullName;
            this.salary = salary;
            this.hireYear = hireYear;
            this.education = education;
        }

        public String getFullName() { return fullName; }
        public double getSalary() { return salary; }

        public int calculateExperience() {
            return Year.now().getValue() - hireYear;
        }

        /** Общая для всех часть премии: 1% оклада за год стажа, но не более 20%. */
        protected final double experienceBonus() {
            return salary * Math.min(calculateExperience(), 20) / 100.0;
        }

        /** Каждая должность обязана сама определить свою надбавку. */
        protected abstract double roleBonus();

        /** Название должности — тоже обязанность наследника. */
        public abstract String getPosition();

        /** Шаблонный метод: итоговая премия = стаж + надбавка за должность. */
        public final double calculateBonus() {
            return experienceBonus() + roleBonus();
        }

        /** Сравнение по премии (по убыванию), при равенстве — по ФИО. */
        @Override
        public int compareTo(Employer other) {
            int byBonus = Double.compare(other.calculateBonus(), this.calculateBonus());
            return byBonus != 0 ? byBonus : fullName.compareTo(other.fullName);
        }

        @Override
        public String toString() {
            return getPosition() + "{fullName='" + fullName + "', salary=" + salary
                    + ", hireYear=" + hireYear + ", education='" + education + "'}";
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Employer e = (Employer) o;
            return Double.compare(salary, e.salary) == 0 && hireYear == e.hireYear
                    && fullName.equals(e.fullName) && Objects.equals(education, e.education);
        }

        @Override
        public int hashCode() {
            return Objects.hash(getClass(), fullName, salary, hireYear, education);
        }
    }

    static class Developer extends Employer {
        private final String language;
        private final int projectsCount;

        public Developer(String fullName, double salary, int hireYear, String education,
                         String language, int projectsCount) {
            super(fullName, salary, hireYear, education);
            this.language = language;
            this.projectsCount = projectsCount;
        }

        @Override
        protected double roleBonus() {
            return getSalary() * 0.02 * projectsCount;
        }

        @Override
        public String getPosition() { return "Разработчик"; }

        @Override
        public String toString() {
            return super.toString() + "[language='" + language + "', projects=" + projectsCount + "]";
        }

        @Override
        public boolean equals(Object o) {
            if (!super.equals(o)) return false;
            Developer d = (Developer) o;
            return projectsCount == d.projectsCount && Objects.equals(language, d.language);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), language, projectsCount);
        }
    }

    static class Teacher extends Employer {
        private final String subject;
        private final int teachingHours;

        public Teacher(String fullName, double salary, int hireYear, String education,
                       String subject, int teachingHours) {
            super(fullName, salary, hireYear, education);
            this.subject = subject;
            this.teachingHours = teachingHours;
        }

        @Override
        protected double roleBonus() {
            return getSalary() * 0.001 * teachingHours;
        }

        @Override
        public String getPosition() { return "Преподаватель"; }

        @Override
        public String toString() {
            return super.toString() + "[subject='" + subject + "', hours=" + teachingHours + "]";
        }

        @Override
        public boolean equals(Object o) {
            if (!super.equals(o)) return false;
            Teacher t = (Teacher) o;
            return teachingHours == t.teachingHours && Objects.equals(subject, t.subject);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), subject, teachingHours);
        }
    }

    static class Manager extends Employer {
        private final int teamSize;

        public Manager(String fullName, double salary, int hireYear, String education, int teamSize) {
            super(fullName, salary, hireYear, education);
            this.teamSize = teamSize;
        }

        @Override
        protected double roleBonus() {
            return getSalary() * 0.015 * teamSize;
        }

        @Override
        public String getPosition() { return "Менеджер"; }

        @Override
        public String toString() {
            return super.toString() + "[teamSize=" + teamSize + "]";
        }

        @Override
        public boolean equals(Object o) {
            return super.equals(o) && teamSize == ((Manager) o).teamSize;
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), teamSize);
        }
    }

    private static void printStaff(List<Employer> staff) {
        for (Employer e : staff) {
            System.out.printf("  %-14s %-28s премия: %,12.2f%n",
                    e.getPosition(), e.getFullName(), e.calculateBonus());
        }
    }

    public static void main(String[] args) {
        // Список общего типа: внутри лежат объекты разных конкретных классов
        List<Employer> staff = new ArrayList<>(List.of(
                new Developer("Иванов Иван Иванович", 150000, 2018, "Бакалавр ИТ", "Java", 7),
                new Developer("Смирнова Ольга Павловна", 170000, 2015, "Магистр ИТ", "Python", 10),
                new Teacher("Петрова Анна Сергеевна", 90000, 2010, "Магистр педагогики", "Математика", 600),
                new Teacher("Кузнецов Дмитрий Олегович", 85000, 2020, "Специалист", "Физика", 450),
                new Manager("Сидоров Пётр Алексеевич", 200000, 2012, "MBA", 12),
                new Manager("Орлова Мария Викторовна", 180000, 2017, "Магистр менеджмента", 8)
        ));

        // Ссылка абстрактного типа на конкретный объект; new Employer(...) — ошибка компиляции
        Employer someone = staff.get(0);
        System.out.println("Ссылка типа Employer указывает на объект класса "
                + someone.getClass().getSimpleName() + ":");
        System.out.println("  " + someone);

        System.out.println("\nИсходный порядок:");
        printStaff(staff);

        double totalBonus = 0;
        for (Employer e : staff) {
            totalBonus += e.calculateBonus(); // вызывается версия roleBonus() нужного наследника
        }

        Collections.sort(staff); // работает благодаря Comparable<Employer>
        System.out.println("\nПосле Collections.sort (по премии, от большей к меньшей):");
        printStaff(staff);

        System.out.printf("%nСуммарный фонд премий: %,.2f%n", totalBonus);
        System.out.println("Лидер по премии: " + staff.get(0).getFullName());
    }
}
