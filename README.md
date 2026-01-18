# Java Contact Manager (CLI)

A terminal-based contact manager written in Java. Supports CRUD-style operations (add, list, search, delete) and stores contacts in a local CSV file.

## Features
- Add contacts (name, phone, email)
- List all contacts
- Search by name, phone, or email (case-insensitive)
- Delete contact by id
- Persists data in `data/contacts.csv`

## Project structure
- `src/ContactManager.java` . main CLI app
- `data/contacts.csv` . stored contacts (CSV)
- `out/` . compiled classes (ignored by git)

## Compile
```bash
javac -d out src/ContactManager.java
```

## Run
Add:
```bash
java -cp out ContactManager add "Alice" "+36-30-111-2222" "alice@test.com"
```

List:
```bash
java -cp out ContactManager list
```

Search:
```bash
java -cp out ContactManager search "bob"
```

Delete:
```bash
java -cp out ContactManager delete 1
```

## Tech
Java . CLI arguments . File I/O . CSV persistence
