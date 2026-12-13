/* ==========================================================================
   CampusKart — Login & Registration API Integration
   ========================================================================== */

(function () {
  function setFieldError(inputEl, errorEl, message) {
    if (!inputEl || !errorEl) return;
    errorEl.textContent = message || "";
    inputEl.classList.toggle("is-invalid", Boolean(message));
  }

  // Show/Hide Password Toggle
  document.querySelectorAll("[data-toggle-password]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const targetId = btn.getAttribute("data-toggle-password");
      const input = document.getElementById(targetId);
      if (!input) return;
      const show = input.type === "password";
      input.type = show ? "text" : "password";
      btn.textContent = show ? "Hide" : "Show";
      btn.setAttribute("aria-pressed", String(show));
    });
  });

  // Login Form Submission
  const loginForm = document.getElementById("loginForm");
  if (loginForm) {
    const identifierInput = document.getElementById("loginIdentifier");
    const identifierError = document.getElementById("loginIdentifierError");
    const passwordInput = document.getElementById("loginPassword");
    const passwordError = document.getElementById("loginPasswordError");
    const forgotPasswordLink = document.getElementById("forgotPasswordLink");

    if (forgotPasswordLink) {
      forgotPasswordLink.addEventListener("click", (e) => {
        e.preventDefault();
        CampusKartUI.showToast(
          "Please contact your campus administrator or register a new student account."
        );
      });
    }

    loginForm.addEventListener("submit", async (e) => {
      e.preventDefault();
      let valid = true;

      const idVal = identifierInput.value.trim();
      const passVal = passwordInput.value;

      if (!idVal) {
        setFieldError(identifierInput, identifierError, "Please enter your college email or student ID.");
        valid = false;
      } else if (idVal.includes("@") && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(idVal)) {
        setFieldError(identifierInput, identifierError, "Please enter a valid email address.");
        valid = false;
      } else if (idVal.length < 4) {
        setFieldError(identifierInput, identifierError, "Student ID must be at least 4 characters.");
        valid = false;
      } else {
        setFieldError(identifierInput, identifierError, "");
      }

      if (!passVal) {
        setFieldError(passwordInput, passwordError, "Please enter your password.");
        valid = false;
      } else if (passVal.length < 6) {
        setFieldError(passwordInput, passwordError, "Password must be at least 6 characters.");
        valid = false;
      } else {
        setFieldError(passwordInput, passwordError, "");
      }

      if (!valid) return;

      const submitBtn = loginForm.querySelector('button[type="submit"]');
      submitBtn.disabled = true;
      try {
        await CampusKartStore.login(idVal, passVal);
        CampusKartUI.showToast("Login successful! Redirecting to dashboard...");
        setTimeout(() => {
          window.location.href = "dashboard.html";
        }, 400);
      } catch (err) {
        setFieldError(passwordInput, passwordError, err.message || "Invalid credentials.");
        CampusKartUI.showToast(err.message || "Login failed.");
        submitBtn.disabled = false;
      }
    });
  }

  // Registration Form Submission
  const registerForm = document.getElementById("registerForm");
  if (registerForm) {
    const fullName = document.getElementById("regFullName");
    const email = document.getElementById("regEmail");
    const studentId = document.getElementById("regStudentId");
    const phone = document.getElementById("regPhone");
    const college = document.getElementById("regCollege");
    const password = document.getElementById("regPassword");
    const confirmPassword = document.getElementById("regConfirmPassword");

    const errors = {
      fullName: document.getElementById("regFullNameError"),
      email: document.getElementById("regEmailError"),
      studentId: document.getElementById("regStudentIdError"),
      phone: document.getElementById("regPhoneError"),
      college: document.getElementById("regCollegeError"),
      password: document.getElementById("regPasswordError"),
      confirmPassword: document.getElementById("regConfirmPasswordError")
    };

    registerForm.addEventListener("submit", async (e) => {
      e.preventDefault();
      let valid = true;

      if (fullName.value.trim().length < 2) {
        setFieldError(fullName, errors.fullName, "Enter your full name (at least 2 characters).");
        valid = false;
      } else {
        setFieldError(fullName, errors.fullName, "");
      }

      if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value.trim())) {
        setFieldError(email, errors.email, "Enter a valid college email address.");
        valid = false;
      } else {
        setFieldError(email, errors.email, "");
      }

      if (!/^[a-zA-Z0-9_-]{4,40}$/.test(studentId.value.trim())) {
        setFieldError(studentId, errors.studentId, "Student ID must be 4–40 letters or numbers.");
        valid = false;
      } else {
        setFieldError(studentId, errors.studentId, "");
      }

      const digitsOnly = phone.value.replace(/\D/g, "");
      if (digitsOnly.length < 10 || digitsOnly.length > 13) {
        setFieldError(phone, errors.phone, "Enter a valid 10-digit Indian phone number.");
        valid = false;
      } else {
        setFieldError(phone, errors.phone, "");
      }

      if (college.value.trim().length < 3) {
        setFieldError(college, errors.college, "Enter your college or university name.");
        valid = false;
      } else {
        setFieldError(college, errors.college, "");
      }

      if (password.value.length < 6) {
        setFieldError(password, errors.password, "Password must be at least 6 characters.");
        valid = false;
      } else {
        setFieldError(password, errors.password, "");
      }

      if (!confirmPassword.value) {
        setFieldError(confirmPassword, errors.confirmPassword, "Please confirm your password.");
        valid = false;
      } else if (confirmPassword.value !== password.value) {
        setFieldError(confirmPassword, errors.confirmPassword, "Passwords do not match.");
        valid = false;
      } else {
        setFieldError(confirmPassword, errors.confirmPassword, "");
      }

      if (!valid) return;

      const submitBtn = registerForm.querySelector('button[type="submit"]');
      submitBtn.disabled = true;

      try {
        await CampusKartStore.register({
          fullName: fullName.value.trim(),
          email: email.value.trim(),
          studentId: studentId.value.trim(),
          collegeName: college.value.trim(),
          phoneNumber: phone.value.trim(),
          password: password.value
        });

        CampusKartUI.showToast("Registration successful! Opening dashboard...");
        setTimeout(() => {
          window.location.href = "dashboard.html";
        }, 450);
      } catch (err) {
        const msg = err.message || "Registration failed.";
        if (msg.toLowerCase().includes("email")) {
          setFieldError(email, errors.email, msg);
        } else if (msg.toLowerCase().includes("student id")) {
          setFieldError(studentId, errors.studentId, msg);
        }
        CampusKartUI.showToast(msg);
        submitBtn.disabled = false;
      }
    });
  }
})();
