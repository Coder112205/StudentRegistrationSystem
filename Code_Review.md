# Code Review – StudentRegistration.java

| # | Category | Location | Finding | Suggested Fix |
|---|----------|----------|---------|---------------|
| 1 | Naming conventions | `add(String n, int a, double g)` | Parameters `n`, `a`, `g` are single letters and don't say what they hold. | Rename to `name`, `age`, `grade`. |
| 2 | Naming conventions | `add()`, `display()`, `s` | Method names are vague (`add` what?, `display` what?). Loop variable `s` is unclear. | Rename to `addStudent()`, `displayStudents()`; loop variable `student`. |
| 3 | Code formatting | Whole file | No comments or Javadoc explaining the purpose of the class or methods; no access modifier on `students`. | Add Javadoc and use `private`. |
| 4 | Logical errors | `add()` | Only the name is stored in the list. Age and grade are printed and then lost. | Create a `Student` class holding name, age, grade and store `Student` objects. |
| 5 | Logical errors | `display()` | Prints names only, so the registration data is incomplete. | Print the full student record (name, age, grade). |
| 6 | Logical errors | `add()` | "Student Added!" is printed even when the data is invalid. | Print success only after validation passes. |
| 7 | Logical errors | `main()` | The same student "John" (20, 85) is added twice and no duplicate check exists. | Reject duplicates before adding. |
| 8 | Input validation | `add("", -5, 150)` | Empty name is accepted. | Reject null, empty or whitespace-only names. |
| 9 | Input validation | `add("", -5, 150)` | Negative age (-5) is accepted. | Enforce a valid age range (e.g., 1–120). |
| 10 | Input validation | `add("", -5, 150)` | Grade of 150 is accepted. | Enforce grade range 0–100. |
| 11 | Exception handling | `add()` / `main()` | No exceptions are thrown or caught. A `null` name would be added silently. | Throw `IllegalArgumentException` for bad input and catch it in `main()`. |
| 12 | Duplicate code | `add()` / `main()` | Repeated `System.out.println` lines and a repeated `add("John", 20, 85)` call. | Move formatting into `Student.toString()` and avoid repeated calls. |
| 13 | Security | `add()` | User input is echoed to the console without being checked, so names with control characters or newlines can forge or corrupt output (log injection). No length limit on names. | Whitelist allowed name characters and limit name length. |
| 14 | Security | `students` field | The list is package-visible and static, so any class can modify it directly. | Make it `private` and expose only controlled methods. |
| 15 | Maintainability | Whole file | All state is static, which makes the code hard to test and extend. | Use a `Student` model and, ideally, instance-based registration logic. |
| 16 | Maintainability | `add()` | Limits such as age and grade ranges would be hard-coded magic numbers if added inline. | Define them as named constants. |

## Summary

The program runs, but it accepts invalid data, loses age and grade information, allows duplicates, and has no error handling. Corrections should address findings 4–13 first (functional correctness and validation), then 1–3 and 14–16 (readability and maintainability).
