# ATM Machine Management System (Java Swing + OOP + SQLite)

## Folder Structure
- `src/` — All 9 Java source files (`Main`, `DatabaseConnection`, `Account`, `Transaction`, `ATMOperations`, `BaseFrame`, `LoginFrame`, `DashboardFrame`, `TransactionFrame`)
- `database/atm_schema_and_data.sql` — SQL table creation script and sample records
- `lib/` — Add `sqlite-jdbc-3.x.x.jar` and `slf4j-api-2.x.x.jar` here

## Sample Demo Accounts
`atm.db` is created and populated automatically on first launch.

| Account Number | Account Holder | PIN  | Starting Balance |
| :---           | :---           | :--- | :---             |
| `1001`         | Ali Raza       | `1234` | Rs. 75,000.00  |
| `1002`         | Ayesha Khan    | `2468` | Rs. 45,000.00  |
| `1003`         | Usman Tariq    | `0567` | Rs. 12,000.00  |

## Quick Start (IntelliJ IDEA)
1. Extract this ZIP and open the `ATMSystem` folder in IntelliJ IDEA.
2. Put `sqlite-jdbc-3.x.x.jar` and `slf4j-api-2.x.x.jar` into `lib/`.
3. Go to **File -> Project Structure -> Libraries -> + -> Java** and add the JARs from `lib/`.
4. Mark `src` as **Sources Root** (if not already marked).
5. Run `Main.java`.

## Quick Start (NetBeans)
1. Create a new **Java with Ant -> Java Application** (uncheck Create Main Class).
2. Copy the 9 `.java` files from `src/` into your project's `src/` (default package).
3. Right-click **Libraries -> Add JAR/Folder** and select the JARs from `lib/`.
4. Set Main Class to `Main` in Project Properties -> Run, then press **F6**.

## Quick Start (Terminal)
```bash
# Windows
javac -cp "lib/*" -d out src/*.java
java -cp "out;lib/*" Main

# Linux / macOS
javac -cp "lib/*" -d out src/*.java
java -cp "out:lib/*" Main
```
