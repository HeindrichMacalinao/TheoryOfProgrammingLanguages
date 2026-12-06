# Java: Arrays, ArrayList, Strings, and OOP

A hands-on study guide covering arrays, `ArrayList`, string manipulation, and object-oriented programming in Java, followed by graded coding practice.

## Table of Contents

1. [Arrays](#part-1-arrays)
2. [ArrayList](#part-2-arraylist)
3. [String Manipulation](#part-3-string-manipulation)
4. [Object-Oriented Programming](#part-4-object-oriented-programming)
5. [Coding Practice](#part-5-coding-practice)
6. [How to Practice Effectively](#how-to-practice-effectively)

---

## Part 1: Arrays

An array is a **fixed-size** container holding elements of the **same type**, stored contiguously in memory and accessed by index (starting at 0).

### Declaring and creating

```java
int[] nums = new int[5];                 // five ints, all default to 0
String[] names = new String[3];          // three Strings, all default to null
int[] scores = {90, 85, 77, 100};        // literal initialization
double[] prices = new double[]{1.5, 2.0};
```

Default values: `0` for numeric types, `false` for boolean, `'\u0000'` for char, `null` for objects.

### Accessing and looping

```java
int[] scores = {90, 85, 77, 100};

System.out.println(scores[0]);        // 90
scores[2] = 80;                       // modify
System.out.println(scores.length);    // 4 (length is a field, no parentheses)

// Classic for loop (use when you need the index)
for (int i = 0; i < scores.length; i++) {
    System.out.println("Index " + i + ": " + scores[i]);
}

// Enhanced for loop (use when you only need values)
for (int s : scores) {
    System.out.println(s);
}
```

Accessing `scores[4]` or `scores[-1]` throws `ArrayIndexOutOfBoundsException`. The last valid index is always `length - 1`.

### Common array algorithms

**Sum and average**

```java
int sum = 0;
for (int s : scores) sum += s;
double avg = (double) sum / scores.length;   // cast first, or you get integer division
```

**Find max**

```java
int max = scores[0];
for (int i = 1; i < scores.length; i++) {
    if (scores[i] > max) max = scores[i];
}
```

**Reverse in place** (two-pointer technique, very common in interviews)

```java
int left = 0, right = scores.length - 1;
while (left < right) {
    int temp = scores[left];
    scores[left] = scores[right];
    scores[right] = temp;
    left++;
    right--;
}
```

**Linear search**

```java
int target = 77, foundAt = -1;
for (int i = 0; i < scores.length; i++) {
    if (scores[i] == target) { foundAt = i; break; }
}
```

### The `Arrays` utility class

```java
import java.util.Arrays;

int[] a = {5, 2, 9, 1};
Arrays.sort(a);                          // [1, 2, 5, 9]
System.out.println(Arrays.toString(a));  // prints readable form
int idx = Arrays.binarySearch(a, 5);     // array MUST be sorted first
int[] copy = Arrays.copyOf(a, 6);        // new array, padded with 0s
int[] part = Arrays.copyOfRange(a, 1, 3);// indices 1 and 2
Arrays.fill(a, 0);                       // set all to 0
System.out.println(Arrays.equals(a, copy));
```

> **Warning:** Never print an array directly with `System.out.println(a)`. It prints a reference such as `[I@1b6d3586`. Use `Arrays.toString()`.

### 2D arrays

```java
int[][] grid = new int[3][4];            // 3 rows, 4 columns
int[][] matrix = {
    {1, 2, 3},
    {4, 5, 6},
    {7, 8, 9}
};

for (int r = 0; r < matrix.length; r++) {
    for (int c = 0; c < matrix[r].length; c++) {
        System.out.print(matrix[r][c] + " ");
    }
    System.out.println();
}
```

### Arrays are reference types

```java
int[] a = {1, 2, 3};
int[] b = a;       // b points to the SAME array
b[0] = 99;
System.out.println(a[0]);   // 99, not a copy!
int[] c = a.clone();        // real copy (or Arrays.copyOf)
```

---

## Part 2: ArrayList

An `ArrayList` is a **resizable** array from `java.util`. It grows and shrinks automatically, but it only holds **objects**, not primitives.

### Creating

```java
import java.util.ArrayList;

ArrayList<String> names = new ArrayList<>();
ArrayList<Integer> nums = new ArrayList<>();   // Integer, not int
```

The `<String>` part is a **generic**. It tells Java what type the list holds, so the compiler can catch mistakes.

For primitives, use wrapper classes: `int` → `Integer`, `double` → `Double`, `char` → `Character`, `boolean` → `Boolean`, `long` → `Long`. Java converts automatically (**autoboxing** / **unboxing**).

### Core methods

```java
ArrayList<String> fruits = new ArrayList<>();

fruits.add("Apple");            // [Apple]
fruits.add("Banana");           // [Apple, Banana]
fruits.add(1, "Cherry");        // insert at index 1 -> [Apple, Cherry, Banana]
fruits.set(0, "Avocado");       // replace -> [Avocado, Cherry, Banana]

String f = fruits.get(1);       // "Cherry"
int size = fruits.size();       // 3 (a method here, unlike array.length)

fruits.remove("Cherry");        // remove by value
fruits.remove(0);               // remove by index
boolean has = fruits.contains("Banana");
int where = fruits.indexOf("Banana");   // -1 if absent
boolean empty = fruits.isEmpty();
fruits.clear();
```

### Looping

```java
for (int i = 0; i < fruits.size(); i++) {
    System.out.println(fruits.get(i));
}

for (String f : fruits) {
    System.out.println(f);
}
```

### Pitfall 1: `remove(int)` vs `remove(Object)` on `ArrayList<Integer>`

```java
ArrayList<Integer> list = new ArrayList<>(List.of(10, 20, 30));
list.remove(1);                     // removes the element AT INDEX 1 -> [10, 30]
list.remove(Integer.valueOf(10));   // removes the VALUE 10 -> [30]
```

### Pitfall 2: Removing while looping

This throws `ConcurrentModificationException`:

```java
for (String f : fruits) {
    if (f.startsWith("A")) fruits.remove(f);   // BAD
}
```

Fix with `removeIf`:

```java
fruits.removeIf(f -> f.startsWith("A"));      // clean and modern
```

Or loop backwards by index:

```java
for (int i = fruits.size() - 1; i >= 0; i--) {
    if (fruits.get(i).startsWith("A")) fruits.remove(i);
}
```

### Sorting and utilities

```java
import java.util.Collections;

ArrayList<Integer> nums = new ArrayList<>(List.of(5, 2, 9, 1));
Collections.sort(nums);                             // ascending
Collections.sort(nums, Collections.reverseOrder()); // descending
Collections.reverse(nums);
int max = Collections.max(nums);
int min = Collections.min(nums);
Collections.swap(nums, 0, 1);

nums.sort(null);                  // another way (natural order)
```

### Converting between array and ArrayList

```java
String[] arr = {"a", "b", "c"};
ArrayList<String> list = new ArrayList<>(Arrays.asList(arr));

String[] back = list.toArray(new String[0]);   // for objects
```

### Array vs ArrayList

| | Array | ArrayList |
|---|---|---|
| Size | Fixed | Dynamic |
| Holds primitives | Yes | No (wrappers only) |
| Length | `arr.length` | `list.size()` |
| Get / set | `arr[i]` | `list.get(i)` / `list.set(i, v)` |
| Speed | Slightly faster | Slight overhead |

`get(i)` is O(1), `add` at the end is amortized O(1), and `add`/`remove` in the middle is O(n) because elements shift.

---

## Part 3: String Manipulation

### Strings are immutable

Once created, a `String` can never change. Every "modification" returns a **new** String.

```java
String s = "hello";
s.toUpperCase();            // result is discarded! s is still "hello"
s = s.toUpperCase();        // now s is "HELLO"
```

### Essential methods

```java
String s = "Hello, World";

s.length();                 // 12
s.charAt(0);                // 'H'
s.indexOf("o");             // 4 (first occurrence)
s.lastIndexOf("o");         // 8
s.indexOf("xyz");           // -1
s.substring(7);             // "World"
s.substring(0, 5);          // "Hello"  (end index is EXCLUSIVE)
s.toUpperCase();            // "HELLO, WORLD"
s.toLowerCase();
s.trim();                   // strips leading/trailing whitespace
s.strip();                  // Unicode-aware version (Java 11+)
s.replace('l', 'L');        // "HeLLo, WorLd"
s.replace("World", "Java"); // "Hello, Java"
s.contains("World");        // true
s.startsWith("Hell");       // true
s.endsWith("d");            // true
s.isEmpty();                // length == 0
s.isBlank();                // empty or only whitespace (Java 11+)
s.concat("!");              // or use +
s.repeat(2);                // "Hello, WorldHello, World" (Java 11+)
```

### Comparing strings: the #1 beginner bug

```java
String a = "java";
String b = new String("java");

a == b;                     // false: compares references
a.equals(b);                // true: compares content
"JAVA".equalsIgnoreCase(a); // true
a.compareTo("kava");        // negative: a comes before (lexicographic)
```

Always use `.equals()` for content. Use `==` only for primitives.

### Splitting and joining

```java
String csv = "red,green,blue";
String[] parts = csv.split(",");        // ["red", "green", "blue"]

String sentence = "  the   quick brown  fox ";
String[] words = sentence.trim().split("\\s+");   // split on one or more spaces

String joined = String.join("-", parts);          // "red-green-blue"
```

### Characters and conversion

```java
char c = 'a';
Character.isDigit(c);
Character.isLetter(c);
Character.isUpperCase(c);
Character.toUpperCase(c);      // 'A'

char[] chars = "hello".toCharArray();
Arrays.sort(chars);
String sorted = new String(chars);      // "ehllo"

int n = Integer.parseInt("123");
double d = Double.parseDouble("3.14");
String s2 = String.valueOf(456);        // "456"

// char arithmetic
int offset = 'c' - 'a';                 // 2
char next = (char) ('a' + 1);           // 'b'
```

### StringBuilder (for efficient modification)

Because strings are immutable, building one in a loop with `+=` creates many temporary objects. Use `StringBuilder`:

```java
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 5; i++) {
    sb.append(i).append(",");
}
sb.setLength(sb.length() - 1);         // remove trailing comma
String result = sb.toString();         // "0,1,2,3,4"

sb.insert(0, "Numbers: ");
sb.reverse();
sb.deleteCharAt(0);
sb.setCharAt(0, 'X');
```

### Classic string algorithms

**Reverse a string**

```java
String rev = new StringBuilder("hello").reverse().toString();
```

**Palindrome check** (two pointers)

```java
static boolean isPalindrome(String s) {
    int l = 0, r = s.length() - 1;
    while (l < r) {
        if (s.charAt(l++) != s.charAt(r--)) return false;
    }
    return true;
}
```

**Count vowels**

```java
int count = 0;
for (char ch : s.toLowerCase().toCharArray()) {
    if ("aeiou".indexOf(ch) != -1) count++;
}
```

**Character frequency** (using an int array)

```java
int[] freq = new int[26];
for (char ch : "banana".toCharArray()) {
    freq[ch - 'a']++;
}
// freq['a' - 'a'] == 3
```

**Anagram check**

```java
static boolean isAnagram(String a, String b) {
    char[] x = a.toCharArray(), y = b.toCharArray();
    Arrays.sort(x);
    Arrays.sort(y);
    return Arrays.equals(x, y);
}
```

### Formatting

```java
String out = String.format("Name: %s, Age: %d, GPA: %.2f", "Ana", 20, 3.8567);
// Name: Ana, Age: 20, GPA: 3.86
System.out.printf("%5d|%-8s|%08.3f%n", 42, "hi", 3.14159);
```

Common specifiers: `%s` string, `%d` integer, `%f` float, `%c` char, `%b` boolean, `%n` newline.

---

## Part 4: Object-Oriented Programming

OOP organizes code around **objects** that bundle data (fields) with behavior (methods). A **class** is the blueprint, and an **object** is an instance built from it.

### Classes, fields, constructors, methods

```java
public class Student {
    // Fields (state)
    private String name;
    private int age;
    private double gpa;

    // Constructor: runs when you do `new Student(...)`
    public Student(String name, int age, double gpa) {
        this.name = name;      // `this` distinguishes the field from the parameter
        this.age = age;
        this.gpa = gpa;
    }

    // Methods (behavior)
    public void study() {
        System.out.println(name + " is studying.");
    }

    public boolean isHonors() {
        return gpa >= 3.5;
    }
}
```

Using it:

```java
Student s1 = new Student("Ana", 20, 3.8);
s1.study();
System.out.println(s1.isHonors());
```

### The four pillars

#### 1. Encapsulation: hide data, control access

Make fields `private` and expose them through **getters/setters**, adding validation where needed.

```java
public class BankAccount {
    private double balance;

    public double getBalance() { return balance; }

    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        balance += amount;
    }

    public boolean withdraw(double amount) {
        if (amount <= 0 || amount > balance) return false;
        balance -= amount;
        return true;
    }
}
```

Nobody can set `balance = -1000` from outside. The class protects its own invariants.

Access modifiers:

| Modifier | Visible to |
|---|---|
| `private` | Same class only |
| *(default)* | Same package |
| `protected` | Package + subclasses |
| `public` | Everywhere |

#### 2. Inheritance: reuse and specialize

```java
public class Animal {
    protected String name;

    public Animal(String name) { this.name = name; }

    public void eat() { System.out.println(name + " eats."); }

    public String sound() { return "..."; }
}

public class Dog extends Animal {
    public Dog(String name) {
        super(name);                 // call the parent constructor FIRST
    }

    @Override
    public String sound() { return "Woof"; }

    public void fetch() { System.out.println(name + " fetches!"); }
}

public class Cat extends Animal {
    public Cat(String name) { super(name); }

    @Override
    public String sound() { return "Meow"; }
}
```

`Dog` inherits `eat()` and `name`, overrides `sound()`, and adds `fetch()`. Java allows only **single** class inheritance. `@Override` makes the compiler verify you are really overriding.

#### 3. Polymorphism: one interface, many behaviors

A parent reference can hold any child object, and the **actual object's** method runs.

```java
ArrayList<Animal> zoo = new ArrayList<>();
zoo.add(new Dog("Rex"));
zoo.add(new Cat("Tom"));
zoo.add(new Animal("Generic"));

for (Animal a : zoo) {
    System.out.println(a.sound());     // Woof, Meow, ...
}
```

To use a child-only method, check and cast:

```java
for (Animal a : zoo) {
    if (a instanceof Dog) {
        ((Dog) a).fetch();
    }
}
// Java 16+: if (a instanceof Dog d) d.fetch();
```

**Overloading vs overriding:** Overloading is the same method name with different parameters in the same class (resolved at compile time). Overriding is a subclass redefining a parent's method with the same signature (resolved at runtime).

#### 4. Abstraction: abstract classes and interfaces

An **abstract class** can't be instantiated and may contain unimplemented methods:

```java
public abstract class Shape {
    public abstract double area();          // subclasses MUST implement

    public void describe() {                // shared concrete method
        System.out.println("Area: " + area());
    }
}

public class Circle extends Shape {
    private double r;
    public Circle(double r) { this.r = r; }
    @Override public double area() { return Math.PI * r * r; }
}

public class Rectangle extends Shape {
    private double w, h;
    public Rectangle(double w, double h) { this.w = w; this.h = h; }
    @Override public double area() { return w * h; }
}
```

An **interface** is a pure contract. A class can implement many:

```java
public interface Payable {
    double calculatePay();
}

public interface Printable {
    void print();
}

public class Employee implements Payable, Printable {
    @Override public double calculatePay() { return 5000; }
    @Override public void print() { System.out.println("Employee"); }
}
```

Use an abstract class for an "is-a" relationship with shared code or state. Use an interface for a capability ("can-do") that unrelated classes might share.

### Static members

`static` belongs to the **class**, not to any one object.

```java
public class Counter {
    private static int count = 0;      // shared by ALL instances
    private final int id;              // `final` = assigned once

    public Counter() {
        count++;
        id = count;
    }

    public static int getCount() { return count; }   // call via Counter.getCount()
}
```

A static method cannot use `this` or access instance fields directly.

### Essential Object methods to override

```java
public class Point {
    private final int x, y;

    public Point(int x, int y) { this.x = x; this.y = y; }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Point)) return false;
        Point p = (Point) o;
        return x == p.x && y == p.y;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(x, y);
    }
}
```

Without `toString()`, printing an object gives something like `Point@1b6d3586`. Without `equals()`, `list.contains(new Point(1,2))` fails because the default compares references. If you override `equals`, always override `hashCode` too.

### Putting it all together: ArrayList of objects

```java
public class Main {
    public static void main(String[] args) {
        ArrayList<Student> roster = new ArrayList<>();
        roster.add(new Student("Ana", 20, 3.8));
        roster.add(new Student("Ben", 21, 3.1));
        roster.add(new Student("Cy", 19, 3.9));

        // Sort by GPA descending
        roster.sort((a, b) -> Double.compare(b.getGpa(), a.getGpa()));

        // Filter
        roster.removeIf(s -> s.getGpa() < 3.2);

        for (Student s : roster) System.out.println(s);
    }
}
```

This assumes `Student` has `getGpa()` and a `toString()`.

---

## Part 5: Coding Practice

Do these by hand in an IDE, without looking up solutions. When stuck, write the logic in plain English first. Wrap each in a `static` method and test it from `main` with at least 3 inputs, including edge cases (empty, single element, negatives).

### Arrays

**Easy**

- [ ] 1. Return the **second largest** element of an `int[]` (assume distinct values).
- [ ] 2. Count how many elements are **even**.
- [ ] 3. Check whether an array is sorted ascending.
- [ ] 4. Rotate an array **right by one** position (`[1,2,3,4]` → `[4,1,2,3]`).

**Medium**

- [ ] 5. **Remove duplicates** from a sorted array in place; return the new length.
- [ ] 6. Given a sorted array and a target, find two numbers that sum to it using two pointers.
- [ ] 7. Move all zeros to the end while preserving the order of non-zeros.
- [ ] 8. Print a 2D matrix's **transpose**, then its **diagonal sum**.

**Hard**

- [ ] 9. **Kadane's algorithm**: find the maximum sum of a contiguous subarray.
- [ ] 10. Rotate an `n×n` matrix 90° clockwise **in place**.

### ArrayList

**Easy**

- [ ] 1. Read a list of integers, then output the sum, min, and max without using `Collections`.
- [ ] 2. Remove all negative numbers from an `ArrayList<Integer>`.
- [ ] 3. Given two lists, return a new list containing the elements that appear in **both**.

**Medium**

- [ ] 4. Remove duplicates from an `ArrayList<String>` while keeping the original order (no `Set` first, then redo it with one).
- [ ] 5. Merge two **sorted** lists into one sorted list in O(n+m).
- [ ] 6. Given a list of words, group them by length and print each group.

### Strings

**Easy**

- [ ] 1. Count the number of **words** in a sentence (handle extra spaces).
- [ ] 2. Reverse each word in a sentence but keep the word order: `"hi there"` → `"ih ereht"`.
- [ ] 3. Check whether a string has **all unique** characters.
- [ ] 4. Capitalize the first letter of every word.

**Medium**

- [ ] 5. Check whether a string is a palindrome **ignoring case, spaces, and punctuation**.
- [ ] 6. Find the **first non-repeating** character.
- [ ] 7. **Compress** a string: `"aaabbc"` → `"a3b2c1"`.
- [ ] 8. Check whether two strings are **rotations** of each other (`"abcd"`, `"cdab"`). Hint: look at `s1 + s1`.
- [ ] 9. Caesar cipher: shift each letter by `k`, wrapping `z` to `a` and preserving case.

**Hard**

- [ ] 10. Find the **longest substring without repeating characters**.
- [ ] 11. Find the **longest palindromic substring** (expand-around-center).
- [ ] 12. Validate balanced parentheses in a string like `"{[()]}"` (you will want a `Stack` or `ArrayDeque`).

### OOP Exercises

#### Exercise A: Library system (encapsulation + ArrayList)

- [ ] Create `Book` with `title`, `author`, `isbn`, `isAvailable`, with a constructor, getters, and `toString()`.
- [ ] Create `Library` holding an `ArrayList<Book>` with the methods `addBook`, `removeBook(isbn)`, `searchByAuthor(author)` (returns a list), `checkout(isbn)`, and `returnBook(isbn)`.
- [ ] Checking out an already-checked-out book should fail gracefully.

#### Exercise B: Shapes (abstraction + polymorphism)

- [ ] Make the abstract `Shape` with `area()` and `perimeter()`. Implement `Circle`, `Rectangle`, and `Triangle`.
- [ ] Put a mix in an `ArrayList<Shape>`, then print the **total area** and the shape with the **largest perimeter**.
- [ ] Sort the list by area.

#### Exercise C: Employees (inheritance + overriding)

- [ ] Base class `Employee` (name, id, `calculatePay()`).
- [ ] Subclasses: `SalariedEmployee` (monthly salary), `HourlyEmployee` (rate × hours, overtime 1.5× past 40 hours), and `Manager` (salary + bonus).
- [ ] Store them all in one list, print a payroll report with `String.format`, and use `instanceof` to count how many of each type exist.

#### Exercise D: Bank (everything together)

- [ ] `Account` (abstract): `accountNumber`, private `balance`, `deposit`, `withdraw`, and an abstract `monthEnd()`.
- [ ] `SavingsAccount` adds interest at `monthEnd()`. `CheckingAccount` deducts a monthly fee and allows an overdraft limit.
- [ ] `Bank` manages an `ArrayList<Account>` with a `transfer(from, to, amount)` method that either fully succeeds or changes nothing.
- [ ] Override `equals`/`hashCode` on account number.

#### Exercise E (Capstone): Text-based inventory app

Build a console menu program (`Scanner`) managing `Product` objects (name, price, quantity).

- [ ] Add and remove products.
- [ ] Update quantity.
- [ ] Search by name (case-insensitive, partial match).
- [ ] List sorted by price.
- [ ] "Low stock" report.
- [ ] Use `ArrayList`, string methods, and at least one interface or abstract class (for instance, `Discountable`).

---

## How to Practice Effectively

1. **Trace by hand first.** Before running code, write the variable values at each loop iteration on paper.
2. **Test edge cases:** empty array/string, one element, all duplicates, `null`.
3. **Read the stack trace** when something crashes. The line number tells you where to look.
4. **Do one topic at a time**, then mix them: array and string problems first, then OOP exercises A → E.

---

## Suggested Next Topics

`HashMap` and `HashSet`, exceptions, generics, Java streams.
