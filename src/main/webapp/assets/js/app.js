// General UI confirmation and double-submit protection helpers
document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll("form").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            var message = form.getAttribute("data-confirm");
            if (message && !window.confirm(message)) {
                event.preventDefault();
                return;
            }
            // Prevent accidental double-clicks on POST forms from sending stale CSRF tokens
            if ((form.method || "").toUpperCase() === "POST" && form.id !== "submit-quiz-form") {
                if (form.dataset.submitted === "true") {
                    event.preventDefault();
                    return;
                }
                form.dataset.submitted = "true";
                // Delay disabling so clicked submit button's name/value (e.g. saveAction) is still sent
                window.setTimeout(function () {
                    form.querySelectorAll("button[type='submit']").forEach(function (btn) {
                        btn.disabled = true;
                    });
                }, 0);
            }
        });
    });
});
