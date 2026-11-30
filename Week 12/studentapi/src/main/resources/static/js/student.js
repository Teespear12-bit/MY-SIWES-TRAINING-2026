document.addEventListener("DOMContentLoaded", () => {
    // grab search box, level dropdown, table, and counter badge
    const studentSearch =
        document.getElementById("studentSearch") ||
        document.querySelector('input[type="search"]') ||
        document.querySelector('input[placeholder*="Search" i]');

    const levelFilter =
        document.getElementById("levelFilter") ||
        document.querySelector('select[name="levelFilter"]');

    const studentsTable =
        document.getElementById("studentsTable") ||
        document.querySelector("table");

    const badgeCount = document.querySelector(".badge-count");

    // lowercase text and squash extra spaces
    function normalizeText(str) {
        return (str || "").toLowerCase().replace(/\s+/g, " ").trim();
    }

    // filter table rows by search text and selected level
    function filterStudentsTable() {
        if (!studentsTable) return;
        const tbody = studentsTable.querySelector("tbody");
        if (!tbody) return;

        const query = normalizeText(studentSearch ? studentSearch.value : "");
        const selectedLevel = normalizeText(levelFilter ? levelFilter.value : "");
        const rows = Array.from(tbody.querySelectorAll("tr"));
        let visibleCount = 0;

        rows.forEach((row) => {
            const cells = Array.from(row.querySelectorAll("td"));
            const isEmptyRow =
                row.dataset.emptyRow === "true" ||
                (cells.length === 1 && cells[0].hasAttribute("colspan"));

            // hide empty state row while filtering
            if (isEmptyRow) {
                row.style.display = query || selectedLevel ? "none" : "";
                return;
            }

            const rowText = normalizeText(row.textContent);
            const matchesQuery = !query || rowText.includes(query);
            const matchesLevel = !selectedLevel || rowText.includes(selectedLevel);

            const show = matchesQuery && matchesLevel;
            row.style.display = show ? "" : "none";
            if (show) {
                visibleCount++;
            }
        });

        // update visible count badge
        if (badgeCount) {
            badgeCount.textContent = String(visibleCount);
        }
    }

    if (studentSearch) {
        studentSearch.addEventListener("input", filterStudentsTable);
        studentSearch.addEventListener("keyup", filterStudentsTable);
        studentSearch.addEventListener("change", filterStudentsTable);

        // stop GET form from reloading the page when filtering live table
        const parentForm = studentSearch.closest("form");
        if (parentForm && studentsTable && parentForm.method.toLowerCase() === "get") {
            parentForm.addEventListener("submit", (event) => {
                event.preventDefault();
                filterStudentsTable();
            });
        }
    }

    if (levelFilter) {
        levelFilter.addEventListener("change", filterStudentsTable);
    }

    // run once on page load
    filterStudentsTable();

    // capitalize first letter of first and last name when leaving input
    ["firstName", "lastName"].forEach((fieldName) => {
        const input = document.querySelector(`input[name="${fieldName}"]`);
        if (!input) return;

        input.addEventListener("blur", () => {
            const trimmed = input.value.trim().replace(/\s+/g, " ");
            if (trimmed) {
                input.value = trimmed.charAt(0).toUpperCase() + trimmed.slice(1);
            }
        });
    });

    // clean and lowercase email when leaving input
    const emailInput = document.querySelector('input[name="email"]');
    if (emailInput) {
        emailInput.addEventListener("blur", () => {
            emailInput.value = emailInput.value.trim().toLowerCase();
        });
    }

    // validate forms before submit
    document.querySelectorAll("form").forEach((form) => {
        form.addEventListener("submit", (event) => {
            if (event.defaultPrevented) return;

            // block blank spaces in required text inputs
            const requiredTextInputs = form.querySelectorAll('input[type="text"][required]');
            for (const input of requiredTextInputs) {
                if (!input.value.trim()) {
                    event.preventDefault();
                    input.focus();
                    input.setCustomValidity("This field cannot be blank.");
                    input.reportValidity();
                    return;
                }
                input.setCustomValidity("");
            }

            // make sure number inputs are greater than 0
            const numberInputs = form.querySelectorAll('input[type="number"]');
            for (const numInput of numberInputs) {
                if (numInput.value !== "" && Number(numInput.value) <= 0) {
                    event.preventDefault();
                    numInput.focus();
                    numInput.setCustomValidity("Please enter a positive number.");
                    numInput.reportValidity();
                    return;
                }
                numInput.setCustomValidity("");
            }
        });

        // clear custom error once user types again
        form.querySelectorAll("input").forEach((input) => {
            input.addEventListener("input", () => input.setCustomValidity(""));
        });
    });

    // confirm before deleting a student
    document.querySelectorAll('a[href*="/students/delete/"]').forEach((link) => {
        link.addEventListener("click", (event) => {
            if (!confirm("Are you sure you want to delete this student record?")) {
                event.preventDefault();
            }
        });
    });

    // confirm before removing a registered course from a student
    document.querySelectorAll('form[action*="/unregister-course"]').forEach((form) => {
        form.addEventListener("submit", (event) => {
            if (!confirm("Remove this course from the student's registered courses?")) {
                event.preventDefault();
            }
        });
    });

    // fade out and remove success/error alerts after 4 seconds
    document.querySelectorAll(".alert-success, .alert-error").forEach((alertBox) => {
        setTimeout(() => {
            alertBox.style.transition = "opacity 0.4s ease";
            alertBox.style.opacity = "0";
            setTimeout(() => alertBox.remove(), 400);
        }, 4000);
    });
});