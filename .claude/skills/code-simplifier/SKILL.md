---
name: code-simplifier
description: Simplifies code by reducing complexity, removing dead code, improving readability, and applying best practices. Use when asked to simplify, clean up, or refactor code for clarity.
allowed-tools: Read, Grep, Glob, Edit, Write, Bash
user-invocable: true
---

# Code Simplifier

When simplifying code, follow these principles:

## Analysis Phase

1. **Identify complexity hotspots**
   - Long methods (>20 lines)
   - Deep nesting (>3 levels)
   - High cyclomatic complexity
   - Duplicate code blocks
   - Unused imports/variables/methods

2. **Check for code smells**
   - Dead code (unreachable, commented out)
   - Magic numbers/strings
   - God classes (too many responsibilities)
   - Long parameter lists
   - Feature envy (method uses another class more than its own)

## Simplification Strategies

1. **Extract methods** - Break long methods into smaller, named pieces
2. **Remove dead code** - Delete unused imports, variables, methods
3. **Flatten conditionals** - Use early returns, guard clauses
4. **Use meaningful names** - Replace cryptic names with descriptive ones
5. **Eliminate duplication** - DRY principle, extract common code
6. **Simplify expressions** - Use built-in methods, modern syntax

## Output Format

For each file analyzed, provide:

```
## [filename]

### Issues Found
- Issue 1: [description]
- Issue 2: [description]

### Simplifications Made
1. [Change description]
2. [Change description]

### Before/After Metrics
- Lines: X -> Y
- Methods: X -> Y
- Complexity: [assessment]
```

## Rules

- Preserve functionality - all tests must still pass
- Make incremental changes - one simplification at a time
- Document non-obvious changes with brief comments
- Prefer readability over cleverness
- Keep backwards compatibility unless explicitly told otherwise
