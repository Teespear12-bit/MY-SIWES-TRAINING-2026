document.addEventListener("DOMContentLoaded", function () {

    // find department search box and table
    let deptSearch = document.getElementById("deptSearch");
    let departmentsTable = document.getElementById("departmentsTable");

    // find course search box, department dropdown, and table
    let courseSearch = document.getElementById("courseSearch");
    let deptFilter = document.getElementById("deptFilter");
    let coursesTable = document.getElementById("coursesTable");

    let badgeCount = document.querySelector(".badge-count");

    // makes text lowercase and removes extra spaces
    function cleanText(text) {
        if (text) {
            return text.toLowerCase().replace(/\s+/g, " ").trim();
        } else {
            return "";
        }
    }

    // checks if a row is the "no records" row
    function isEmptyRow(row) {
        let cells = row.querySelectorAll("td");
        if (row.dataset.emptyRow === "true") {
            return true;
        } else if (cells.length === 1 && cells[0].hasAttribute("colspan")) {
            return true;
        } else {
            return false;
        }
    }

    // filter departments table
    function filterDepartments() {
        if (departmentsTable) {
            let rows = departmentsTable.querySelectorAll("tbody tr");
            let searchText = "";
            if (deptSearch) {
                searchText = cleanText(deptSearch.value);
            }

            let count = 0;

            for (let i = 0; i < rows.length; i++) {
                let row = rows[i];

                if (isEmptyRow(row)) {
                    if (searchText !== "") {
                        row.style.display = "none";
                    } else {
                        row.style.display = "";
                    }
                } else {
                    let rowText = cleanText(row.textContent);
                    if (searchText === "" || rowText.includes(searchText)) {
                        row.style.display = "";
                        count = count + 1;
                    } else {
                        row.style.display = "none";
                    }
                }
            }

            if (badgeCount) {
                badgeCount.textContent = count;
            }
        }
    }

    // filter courses table
    function filterCourses() {
        if (coursesTable) {
            let rows = coursesTable.querySelectorAll("tbody tr");
            let searchText = "";
            let selectedDept = "";

            if (courseSearch) {
                searchText = cleanText(courseSearch.value);
            }
            if (deptFilter) {
                selectedDept = cleanText(deptFilter.value);
            }

            let count = 0;

            for (let i = 0; i < rows.length; i++) {
                let row = rows[i];

                if (isEmptyRow(row)) {
                    if (searchText !== "" || selectedDept !== "") {
                        row.style.display = "none";
                    } else {
                        row.style.display = "";
                    }
                } else {
                    let rowText = cleanText(row.textContent);
                    let matchesSearch = true;
                    let matchesDept = true;

                    if (searchText !== "" && !rowText.includes(searchText)) {
                        matchesSearch = false;
                    }
                    if (selectedDept !== "" && !rowText.includes(selectedDept)) {
                        matchesDept = false;
                    }

                    if (matchesSearch && matchesDept) {
                        row.style.display = "";
                        count = count + 1;
                    } else {
                        row.style.display = "none";
                    }
                }
            }

            if (badgeCount) {
                badgeCount.textContent = count;
            }
        }
    }

    if (deptSearch) {
        deptSearch.addEventListener("input", filterDepartments);
    }
    filterDepartments();

    if (courseSearch) {
        courseSearch.addEventListener("input", filterCourses);
    }
    if (deptFilter) {
        deptFilter.addEventListener("change", filterCourses);
    }
    filterCourses();


    // uppercase course code while typing and clean spacing on blur
    let courseCodeInputs = document.querySelectorAll('input[name="courseCode"]');
    for (let i = 0; i < courseCodeInputs.length; i++) {
        let codeInput = courseCodeInputs[i];

        codeInput.addEventListener("input", function () {
            codeInput.value = codeInput.value.toUpperCase();
        });

        codeInput.addEventListener("blur", function () {
            codeInput.value = codeInput.value.trim().replace(/\s+/g, " ").toUpperCase();
        });
    }


    // form validation for departments and courses
    let forms = document.querySelectorAll("form");
    for (let i = 0; i < forms.length; i++) {
        let form = forms[i];

        form.addEventListener("submit", function (event) {
            if (event.defaultPrevented) {
                return;
            }

            // check required text inputs are not blank
            let textInputs = form.querySelectorAll('input[type="text"][required]');
            for (let j = 0; j < textInputs.length; j++) {
                let input = textInputs[j];
                if (input.value.trim() === "") {
                    event.preventDefault();
                    input.focus();
                    input.setCustomValidity("Please enter a valid non-empty value.");
                    input.reportValidity();
                    return;
                } else {
                    input.setCustomValidity("");
                }
            }

            // check credit units are between 1 and 6
            let unitsInput = form.querySelector('input[name="creditUnits"]');
            if (unitsInput && unitsInput.value !== "") {
                let units = Number(unitsInput.value);
                if (!Number.isInteger(units) || units < 1 || units > 6) {
                    event.preventDefault();
                    unitsInput.focus();
                    unitsInput.setCustomValidity("Credit units must be a whole number between 1 and 6.");
                    unitsInput.reportValidity();
                    return;
                } else {
                    unitsInput.setCustomValidity("");
                }
            }
        });

        // clear error messages when typing again
        let allInputs = form.querySelectorAll("input");
        for (let m = 0; m < allInputs.length; m++) {
            let box = allInputs[m];
            box.addEventListener("input", function () {
                box.setCustomValidity("");
            });
        }
    }


    // ask before deleting a department or course
    let deleteLinks = document.querySelectorAll('a[href*="/departments/delete/"], a[href*="/courses/delete/"]');
    for (let i = 0; i < deleteLinks.length; i++) {
        deleteLinks[i].addEventListener("click", function (event) {
            let answer = confirm("Are you sure you want to delete this record?");
            if (answer === false) {
                event.preventDefault();
            }
        });
    }


    // hide alert messages after 4 seconds
    let alerts = document.querySelectorAll(".alert-success, .alert-error");
    for (let i = 0; i < alerts.length; i++) {
        let alertBox = alerts[i];
        setTimeout(function () {
            alertBox.style.transition = "opacity 0.4s ease";
            alertBox.style.opacity = "0";
            setTimeout(function () {
                alertBox.remove();
            }, 400);
        }, 4000);
    }

});