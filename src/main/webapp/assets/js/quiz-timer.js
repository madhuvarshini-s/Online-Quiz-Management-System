/**
 * Online Quiz Exam Controller:
 * - Displays countdown timer using server-calculated remainingSeconds
 * - Periodically re-syncs with server clock to avoid drift/tampering
 * - Navigates between questions and updates the question palette
 * - Auto-saves selected options via AJAX with CSRF token
 * - Automatically submits the quiz when time reaches zero
 *
 * NOTE: The server independently enforces expires_at on every save and submit.
 */
(function () {
    "use strict";

    var config = document.getElementById("exam-config");
    if (!config) {
        return;
    }

    var saveUrl = config.getAttribute("data-save-url");
    var timeUrl = config.getAttribute("data-time-url");
    var csrfToken = config.getAttribute("data-csrf");
    var remainingSeconds = parseInt(config.getAttribute("data-remaining-seconds"), 10);
    if (isNaN(remainingSeconds) || remainingSeconds < 0) {
        remainingSeconds = 0;
    }

    var timerEl = document.getElementById("countdown-timer");
    var timerBox = document.getElementById("timer-box");
    var submitForm = document.getElementById("submit-quiz-form");
    var autoSubmitInput = document.getElementById("auto-submitted-input");
    var saveStatusEl = document.getElementById("save-status");
    var answeredCountEl = document.getElementById("answered-count");
    var questionCards = Array.prototype.slice.call(document.querySelectorAll(".exam-question-card"));
    var paletteBtns = Array.prototype.slice.call(document.querySelectorAll(".palette-btn"));

    var currentIndex = 0;
    var submitting = false;
    var timerInterval = null;
    var syncInterval = null;

    function formatTime(totalSeconds) {
        var secs = Math.max(0, Math.floor(totalSeconds));
        var hours = Math.floor(secs / 3600);
        var mins = Math.floor((secs % 3600) / 60);
        var rem = secs % 60;
        var pad = function (n) { return n < 10 ? "0" + n : String(n); };
        if (hours > 0) {
            return pad(hours) + ":" + pad(mins) + ":" + pad(rem);
        }
        return pad(mins) + ":" + pad(rem);
    }

    function updateTimerDisplay() {
        if (!timerEl || !timerBox) {
            return;
        }
        timerEl.textContent = formatTime(remainingSeconds);
        timerBox.classList.remove("timer-ok", "timer-warn", "timer-danger");
        if (remainingSeconds <= 60) {
            timerBox.classList.add("timer-danger");
        } else if (remainingSeconds <= 300) {
            timerBox.classList.add("timer-warn");
        } else {
            timerBox.classList.add("timer-ok");
        }
    }

    function triggerAutoSubmit() {
        if (submitting) {
            return;
        }
        submitting = true;
        if (timerInterval) clearInterval(timerInterval);
        if (syncInterval) clearInterval(syncInterval);
        setSaveStatus("Time expired! Submitting quiz...", "error");
        disableAllInputs();
        if (autoSubmitInput) {
            autoSubmitInput.value = "true";
        }
        if (submitForm) {
            submitForm.submit();
        }
    }

    function disableAllInputs() {
        document.querySelectorAll(".exam-option input[type='radio']").forEach(function (radio) {
            radio.disabled = true;
        });
    }

    function setSaveStatus(text, type) {
        if (!saveStatusEl) {
            return;
        }
        saveStatusEl.textContent = text;
        saveStatusEl.classList.remove("saved", "error");
        if (type) {
            saveStatusEl.classList.add(type);
        }
    }

    function updateAnsweredCount() {
        var count = document.querySelectorAll(".palette-btn.answered").length;
        if (answeredCountEl) {
            answeredCountEl.textContent = String(count);
        }
    }

    function showQuestion(index) {
        if (index < 0 || index >= questionCards.length) {
            return;
        }
        currentIndex = index;
        questionCards.forEach(function (card, i) {
            card.classList.toggle("hidden", i !== currentIndex);
        });
        paletteBtns.forEach(function (btn, i) {
            btn.classList.toggle("current", i === currentIndex);
        });
        var prevBtn = document.getElementById("prev-question-btn");
        var nextBtn = document.getElementById("next-question-btn");
        if (prevBtn) prevBtn.disabled = currentIndex === 0;
        if (nextBtn) nextBtn.disabled = currentIndex === questionCards.length - 1;
    }

    function saveAnswer(questionId, optionId) {
        if (submitting) {
            return;
        }
        setSaveStatus("Saving...", "");

        var body = new URLSearchParams();
        body.append("questionId", questionId);
        body.append("optionId", optionId);

        fetch(saveUrl, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8",
                "X-CSRF-Token": csrfToken,
                "X-Requested-With": "XMLHttpRequest",
                "Accept": "application/json"
            },
            body: body.toString()
        })
        .then(function (resp) {
            return resp.json().then(function (data) {
                return { status: resp.status, data: data };
            });
        })
        .then(function (result) {
            var data = result.data || {};
            if (result.status === 401) {
                setSaveStatus("Session expired. Please log in again.", "error");
                return;
            }
            if (data.expired) {
                submitting = true;
                disableAllInputs();
                setSaveStatus(data.message || "Time expired.", "error");
                if (data.redirectUrl) {
                    window.location.href = data.redirectUrl;
                }
                return;
            }
            if (data.saved) {
                if (typeof data.remainingSeconds === "number") {
                    remainingSeconds = data.remainingSeconds;
                    updateTimerDisplay();
                }
                var cardIdx = questionCards.findIndex(function (c) {
                    return c.getAttribute("data-question-id") === String(questionId);
                });
                if (cardIdx >= 0 && paletteBtns[cardIdx]) {
                    paletteBtns[cardIdx].classList.add("answered");
                    updateAnsweredCount();
                }
                setSaveStatus("All changes saved", "saved");
            } else {
                setSaveStatus(data.message || "Could not save answer.", "error");
            }
        })
        .catch(function () {
            setSaveStatus("Network issue while saving. Please check your connection.", "error");
        });
    }

    function syncServerTime() {
        if (submitting || !timeUrl) {
            return;
        }
        fetch(timeUrl, {
            method: "GET",
            headers: {
                "X-Requested-With": "XMLHttpRequest",
                "Accept": "application/json"
            }
        })
        .then(function (resp) { return resp.ok ? resp.json() : null; })
        .then(function (data) {
            if (!data) return;
            if (data.submitted && data.redirectUrl) {
                submitting = true;
                window.location.href = data.redirectUrl;
                return;
            }
            if (typeof data.remainingSeconds === "number") {
                remainingSeconds = data.remainingSeconds;
                updateTimerDisplay();
                if (remainingSeconds <= 0) {
                    triggerAutoSubmit();
                }
            }
        })
        .catch(function () {
            // Keep ticking locally until next sync succeeds
        });
    }

    // Bind radio option changes
    document.querySelectorAll(".exam-option input[type='radio']").forEach(function (radio) {
        radio.addEventListener("change", function () {
            var qId = radio.getAttribute("data-question-id");
            var optId = radio.value;
            var card = radio.closest(".exam-question-card");
            if (card) {
                card.querySelectorAll(".exam-option").forEach(function (lbl) {
                    lbl.classList.remove("selected");
                });
            }
            var parentLabel = radio.closest(".exam-option");
            if (parentLabel) {
                parentLabel.classList.add("selected");
            }
            saveAnswer(qId, optId);
        });
    });

    // Bind question palette buttons
    paletteBtns.forEach(function (btn, idx) {
        btn.addEventListener("click", function () {
            showQuestion(idx);
        });
    });

    // Bind Prev / Next navigation buttons
    var prevBtn = document.getElementById("prev-question-btn");
    var nextBtn = document.getElementById("next-question-btn");
    if (prevBtn) {
        prevBtn.addEventListener("click", function () {
            showQuestion(currentIndex - 1);
        });
    }
    if (nextBtn) {
        nextBtn.addEventListener("click", function () {
            showQuestion(currentIndex + 1);
        });
    }

    // Prevent double-clicking manual Submit button
    if (submitForm) {
        submitForm.addEventListener("submit", function (event) {
            if (submitting) {
                event.preventDefault();
                return;
            }
            if (autoSubmitInput && autoSubmitInput.value !== "true") {
                var answered = document.querySelectorAll(".palette-btn.answered").length;
                var total = questionCards.length;
                var msg = "Submit quiz now? You have answered " + answered + " of " + total + " questions.";
                if (!window.confirm(msg)) {
                    event.preventDefault();
                    return;
                }
            }
            submitting = true;
            if (timerInterval) clearInterval(timerInterval);
            if (syncInterval) clearInterval(syncInterval);
            var manualBtn = document.getElementById("manual-submit-btn");
            if (manualBtn) {
                manualBtn.disabled = true;
                manualBtn.textContent = "Submitting...";
            }
        });
    }

    // Initialize view & timers
    showQuestion(0);
    updateAnsweredCount();
    updateTimerDisplay();

    if (remainingSeconds <= 0) {
        triggerAutoSubmit();
        return;
    }

    timerInterval = setInterval(function () {
        if (submitting) return;
        remainingSeconds -= 1;
        updateTimerDisplay();
        if (remainingSeconds <= 0) {
            triggerAutoSubmit();
        }
    }, 1000);

    // Re-sync remaining seconds with the server every 30 seconds
    syncInterval = setInterval(syncServerTime, 30000);
})();
