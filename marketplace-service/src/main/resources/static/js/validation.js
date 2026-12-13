// Group 7 Project - COMP303_001
// NAME: Parineet Kaur | STUDENT ID: <your number>
// Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
// DATE: 2026-12-13
// Live (real-time) form validation: checks each field while the user types
// and shows an error message immediately under the field.

document.addEventListener("DOMContentLoaded", function () {

    // every form with class="validate" gets live validation
    document.querySelectorAll("form.validate").forEach(function (form) {

        var fields = form.querySelectorAll("input:not([type=hidden]), select, textarea");

        fields.forEach(function (field) {
            // validate while typing and when leaving the field
            field.addEventListener("input", function () { validateField(field); });
            field.addEventListener("blur", function () { validateField(field); });
        });

        // block submit if anything is still invalid
        form.addEventListener("submit", function (e) {
            var allValid = true;
            fields.forEach(function (field) {
                if (!validateField(field)) allValid = false;
            });
            if (!allValid) e.preventDefault();
        });
    });

    // checks one field, shows/hides its message, returns true if valid
    function validateField(field) {
        var message = getMessage(field);
        var errorBox = field.parentElement.querySelector(".field-error");

        // create the message element the first time
        if (!errorBox) {
            errorBox = document.createElement("small");
            errorBox.className = "field-error";
            field.insertAdjacentElement("afterend", errorBox);
        }

        errorBox.textContent = message;
        field.classList.toggle("invalid", message !== "");
        field.classList.toggle("valid", message === "" && field.value !== "");
        return message === "";
    }

    // returns an error message, or "" if the field is valid
    function getMessage(field) {
        var v = field.validity;
        if (v.valueMissing)    return "This field is required.";
        if (v.typeMismatch && field.type === "email") return "Enter a valid email address.";
        if (v.patternMismatch) return field.dataset.error || "Invalid format.";
        if (v.tooShort)        return "Must be at least " + field.minLength + " characters.";
        if (v.rangeUnderflow)  return "Must be " + field.min + " or more.";
        if (v.stepMismatch)    return "Use at most 2 decimal places.";
        if (v.badInput)        return "Enter a valid number.";
        return "";
    }
});
