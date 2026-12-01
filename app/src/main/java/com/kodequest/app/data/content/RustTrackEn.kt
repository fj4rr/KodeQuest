package com.kodequest.app.data.content

import com.kodequest.app.data.Track
import com.kodequest.app.data.TrackId
import com.kodequest.app.data.VisualKind

/** English version of [RustTrack]. Lesson IDs must match so progress carries over. */
val RustTrackEn = Track(
    id = TrackId.RUST,
    title = "Rust",
    tagline = "As fast as C, as safe as a modern language",
    description = "Rust kills memory bugs like use-after-free and data races at compile time thanks to its ownership system. It's used in the Linux kernel, Android, Windows, and tons of modern security tools.",
    icon = "Rs",
    sources = listOf(Sources.RUST_BOOK, Sources.RUST_BY_EXAMPLE, Sources.RUSTLINGS, Sources.CWE),
    modules = listOf(
        module("Getting Started") {
            lesson("rs-hello", "Hello, Rust!", "Cargo, main, let, and mut", 8) {
                h("The Rust ecosystem")
                p("You install Rust with **rustup**. Projects are managed by **Cargo**: it creates projects, downloads dependencies (*crates*), builds, tests, and runs.")
                code("bash", """
                    cargo new hello
                    cd hello
                    cargo run
                """)
                code("rust", """
                    fn main() {
                        let name = "Ferris";        // immutable by default
                        let mut level = 1;          // mut = allowed to change
                        level += 1;
                        println!("{name} reached level {level}!");
                    }
                """, "src/main.rs")
                bullets(
                    "`println!` is a **macro** (see the `!`), not a regular function.",
                    "Variables are **immutable** by default: safer and easier to reason about.",
                    "Shadowing: `let x = x + 1;` makes a new variable with the same name.",
                )
                tip("`cargo clippy` gives style and bug suggestions, `cargo fmt` tidies your code. Get used to both.")
                fun_("Rust's mascot is a crab called **Ferris**. Rust fans call themselves *Rustaceans*.")
                video("5C_HPTJg5ek", "Rust in 100 Seconds", "Fireship")
                video("MsocPEZBd-M", "Rust Programming Course for Beginners", "freeCodeCamp.org")

                mcq("Which keyword makes a variable changeable?", listOf("var", "mut", "mutable", "let!"), 1, "`let mut x`.")
                tf("Rust variables are immutable by default.", true, "You have to write `mut` to change them.")
                mcq("The `!` in `println!` means...", listOf("Dangerous function", "Macro", "Negation", "Must be called"), 1, "Macros get expanded at compile time.")
                fill("Create a new project:", "cargo ___ myproject", listOf("init-project", "new", "make", "create"), 1, "`cargo new`.")
                output("What does it print?", """
                    let x = 5;
                    let x = x * 2;
                    println!("{x}");
                """, "10", why = "Shadowing creates a new x equal to 10.")

                cyber {
                    blue("Microsoft and Google have reported that around 70% of serious vulnerabilities in their products are memory safety bugs. Rust wipes out most of those bug classes in safe code.")
                    red("Lots of modern offensive tools are written in Rust too (like RustScan, feroxbuster) because they're fast and ship as a single static binary that's easy to move around.")
                }
                source(Sources.RUST_BOOK)
            }

            lesson("rs-basics", "Types & Control Flow", "Scalar types, if as an expression, loops", 10) {
                h("Scalar types")
                code("rust", """
                    let a: i32 = -42;      // signed 32-bit
                    let b: u8 = 255;       // unsigned 8-bit
                    let c: f64 = 3.14;
                    let d: bool = true;
                    let e: char = '🦀';    // 4 bytes, Unicode
                """)
                p("In debug builds, integer overflow causes a **panic**. In release builds, it wraps. Use `checked_add`, `wrapping_add`, or `saturating_add` to make your intent explicit.")
                h("if is an expression")
                code("rust", """
                    let score = 88;
                    let grade = if score >= 90 { "A" } else { "B" };
                """)
                h("Three kinds of loops")
                code("rust", """
                    let mut n = 0;
                    let result = loop {
                        n += 1;
                        if n == 5 { break n * 10; }   // loop can return a value
                    };

                    while n > 0 { n -= 1; }

                    for i in 0..3 { println!("{i}"); }      // 0 1 2
                    for i in (1..=3).rev() { println!("{i}"); } // 3 2 1
                """)

                mcq("The range `1..=3` contains...", listOf("1, 2", "1, 2, 3", "0, 1, 2, 3", "2, 3"), 1, "`..=` is inclusive.")
                output("What does it print?", """
                    let x = if 3 > 2 { 10 } else { 20 };
                    println!("{x}");
                """, "10", why = "if is an expression that evaluates to 10.")
                tf("In a debug build, overflowing a `u8` triggers a panic.", true, "Debug builds turn on overflow checks.")
                fill("Addition that never panics and caps at the limit:", "let x: u8 = 250;\nlet y = x.___(10); // 255", listOf("checked_add", "wrapping_add", "saturating_add", "add"), 2, "saturating_add caps at 255.")
                output("What does it print?", """
                    let mut n = 0;
                    let r = loop { n += 2; if n > 5 { break n; } };
                    println!("{r}");
                """, "6", why = "n: 2, 4, 6 → stops at 6.")

                cyber {
                    blue("`checked_*` functions force you to handle overflow explicitly, preventing the CWE-190 bugs that happen all the time in C when computing buffer lengths.")
                    red("In release builds, overflow wraps without panicking. When auditing Rust code, look for size/index math that doesn't use checked arithmetic.")
                }
                source(Sources.RUST_BOOK); source(Sources.RUST_BY_EXAMPLE)
            }
        },

        module("Ownership: The Heart of Rust") {
            lesson("rs-ownership", "Ownership", "Move, Copy, and drop", 15) {
                h("The three ownership rules")
                bullets(
                    "Every value has one **owner**.",
                    "There can only be **one owner** at a time.",
                    "When the owner goes out of scope, the value is **dropped** (memory freed).",
                )
                code("rust", """
                    let s1 = String::from("halo");  // the text lives on the heap
                    let s2 = s1;                     // ownership MOVES to s2
                    // println!("{s1}");  // ERROR: s1 isn't valid anymore
                    println!("{s2}");
                """)
                visual(VisualKind.RUST_OWNERSHIP)
                p("Why move? If `s1` and `s2` both pointed to the same heap data, both would try to free it when they go out of scope: a **double free**. Rust blocks that at compile time.")
                h("Copy vs Clone")
                code("rust", """
                    let a = 5;
                    let b = a;          // i32 is Copy: a is still valid
                    let s = String::from("x");
                    let t = s.clone();  // explicit heap copy (costly)
                """)
                h("Ownership and functions")
                code("rust", """
                    fn take(s: String) { println!("{s}"); } // s is dropped here
                    let text = String::from("hi");
                    take(text);
                    // text can't be used anymore
                """)
                video("79phqVpE7cU", "Rust: What is Ownership and Borrowing?", "YouTube")

                tf("After `let s2 = s1;` (a String), s1 can still be used.", false, "The String got moved, s1 is invalid.")
                mcq("Which type is Copy?", listOf("String", "Vec<i32>", "i32", "Box<i32>"), 2, "Simple scalar types implement Copy.")
                mcq("What problem do move rules prevent?", listOf("Integer overflow", "Double free", "SQL injection", "Deadlock"), 1, "Only one owner will ever free the memory.")
                fill("Copy a String's contents explicitly:", "let a = String::from(\"x\");\nlet b = a.___();", listOf("copy", "clone", "dup", "to_owned_ref"), 1, "`.clone()` copies the heap data.")
                output("What does it print?", """
                    let a = 7;
                    let b = a;
                    println!("{}", a + b);
                """, "14", why = "i32 is Copy, so a is still usable.")

                cyber {
                    blue("Ownership wipes out CWE-415 (Double Free) and CWE-416 (Use After Free) in safe code, two bug classes that get exploited constantly in browsers and kernels.")
                    red("Memory bugs in Rust usually hide in `unsafe` blocks or FFI calls into C. When auditing, grep for `unsafe`, `transmute`, and raw pointers.")
                }
                source(Sources.RUST_BOOK); source(Sources.CWE)
            }

            lesson("rs-borrowing", "Borrowing & Slices", "&, &mut, and the borrowing rules", 14) {
                h("Borrowing without taking")
                code("rust", """
                    fn length(s: &String) -> usize { s.len() }   // read borrow

                    fn add_bang(s: &mut String) { s.push('!'); } // write borrow

                    let mut text = String::from("hi");
                    let n = length(&text);
                    add_bang(&mut text);
                """)
                h("Borrow checker rules")
                bullets(
                    "You can have **many** `&T` references at once, OR",
                    "Exactly **one** `&mut T` reference, never both.",
                    "References must always be valid (no *dangling*).",
                )
                p("These rules prevent **data races** at compile time: one part of the code can't be reading while another part writes the same data.")
                code("rust", """
                    let mut v = vec![1, 2, 3];
                    let first = &v[0];
                    // v.push(4);  // ERROR: push might move the buffer, first would dangle
                    println!("{first}");
                """)
                h("Slices")
                code("rust", """
                    let s = String::from("reverse engineering");
                    let word1: &str = &s[0..7];      // "reverse"
                    let arr = [1, 2, 3, 4];
                    let middle: &[i32] = &arr[1..3]; // [2, 3]
                """)
                visual(VisualKind.RUST_OWNERSHIP)

                mcq("How many active `&mut` can exist for one piece of data at a time?", listOf("0", "1", "2", "Unlimited"), 1, "Only one mutable borrow.")
                tf("You can have &T and &mut T to the same data at the same time.", false, "Nope, that's exactly what prevents data races.")
                fill("A function that changes a borrowed String:", "fn f(s: ___) { s.push('x'); }", listOf("String", "&String", "&mut String", "*String"), 2, "You need a mutable reference.")
                output("What does it print?", """
                    let a = [10, 20, 30, 40];
                    let s = &a[1..3];
                    println!("{}", s.len());
                """, "2", why = "Indexes 1 and 2 → 2 elements.")
                mcq("Why is `v.push(4)` rejected while `&v[0]` is still alive?", listOf("The Vec is full", "push may reallocate the buffer so the reference dangles", "Rust doesn't support push", "Because of the number 4"), 1, "Reallocation moves the data to a new address.")

                cyber {
                    blue("Iterator invalidation (the same bug in C++ `std::vector`) has caused real CVEs. The borrow checker rejects it at compile time.")
                    red("When analyzing Rust binaries, mangled `_ZN...` symbol names and lots of bounds-check panic handlers (`panic_bounds_check`) are dead giveaways.")
                }
                source(Sources.RUST_BOOK)
            }

            lesson("rs-enums", "Structs, Enums & Errors", "match, Option, Result, and the ? operator", 15) {
                h("Struct & impl")
                code("rust", """
                    struct Player { name: String, xp: u32 }

                    impl Player {
                        fn level_up(&mut self, amount: u32) { self.xp += amount; }
                    }
                """)
                h("Enum + match")
                code("rust", """
                    enum Packet { Tcp { port: u16 }, Udp { port: u16 }, Icmp }

                    fn describe(p: &Packet) -> String {
                        match p {
                            Packet::Tcp { port: 22 } => "SSH".into(),
                            Packet::Tcp { port } => format!("TCP {port}"),
                            Packet::Udp { port } => format!("UDP {port}"),
                            Packet::Icmp => "ping".into(),
                        }
                    }
                """)
                p("`match` has to be **exhaustive**: every possibility must be handled, and the compiler complains if you miss one.")
                h("No null: Option")
                code("rust", """
                    fn find(id: u32) -> Option<&'static str> {
                        if id == 1 { Some("admin") } else { None }
                    }
                    if let Some(user) = find(1) { println!("{user}"); }
                """)
                h("Errors as values: Result")
                code("rust", """
                    use std::fs;
                    use std::io;

                    fn read_config() -> Result<String, io::Error> {
                        let content = fs::read_to_string("config.toml")?;  // ? = return the error if it fails
                        Ok(content.trim().to_string())
                    }
                """)
                warn("`.unwrap()` panics on failure. Fine for prototypes, avoid it in production code that handles untrusted input.")
                video("BpPEoZW5IiY", "Learn Rust Programming - Complete Course", "freeCodeCamp.org")

                mcq("What replaces null in Rust?", listOf("nil", "Option<T>", "Result<T>", "void"), 1, "`Option` = Some(T) or None.")
                tf("A Rust match must handle every possibility.", true, "Exhaustiveness checking.")
                fill("Propagate errors the short way:", "let content = fs::read_to_string(path)___;", listOf("!", "?", ".try", "??"), 1, "The `?` operator.")
                mcq("`.unwrap()` on `None` will...", listOf("Return 0", "Panic", "Return null", "Be ignored"), 1, "unwrap panics on None/Err.")
                arrange("Build a function that handles an Option:", "match find(id) {", "    Some(u) => println!(\"{u}\"),", "    None => println!(\"not found\"),", "}", why = "match with two arms, then close it.")

                cyber {
                    blue("Parsing network input with enums + exhaustive match makes parsers tougher against malicious input. Projects like rustls (TLS) use this approach.")
                    blue("A panic from `unwrap` on untrusted input is a Denial of Service bug. Fuzzing with `cargo fuzz` helps find them.")
                    red("When fuzzing Rust targets in a lab, panics are interesting crashes: usually DoS, sometimes a sign of broken `unsafe` logic.")
                }
                source(Sources.RUST_BOOK); source(Sources.RUST_BY_EXAMPLE)
            }
        }
    ),
)
