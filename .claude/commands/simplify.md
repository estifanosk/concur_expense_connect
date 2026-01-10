---
description: Simplify code in the repository - removes dead code, reduces complexity, improves readability
---

# Code Simplification

Analyze and simplify the codebase. If arguments are provided, focus on those specific files or directories: "$ARGUMENTS"

## Steps

1. **Scan the codebase** for Java files in `src/main/java/`
2. **Identify issues** in each file:
   - Unused imports
   - Dead/commented code
   - Complex methods
   - Code duplication
   - Poor naming
3. **Apply simplifications** following these priorities:
   - Remove unused imports (safe, no behavior change)
   - Delete dead code (commented out, unreachable)
   - Simplify conditionals (early returns, guard clauses)
   - Extract methods if >20 lines
   - Improve variable/method names if unclear
4. **Verify** the build still works after changes
5. **Report** a summary of all changes made

## Constraints

- Do NOT change public API signatures
- Do NOT remove TODO comments
- Preserve all Javadoc comments
- Run `mvn clean package -q` after changes to verify build
