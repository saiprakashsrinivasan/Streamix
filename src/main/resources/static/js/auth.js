const API_BASE = "/api";

function showMessage(element, text, type = "error") {
  element.textContent = text;
  element.className = `message ${type}`;
}

async function sendAuthRequest(path, payload) {
  const response = await fetch(`${API_BASE}/auth/${path}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });

  const data = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new Error(data.detail || data.message || data.error || "Request failed. Please try again.");
  }
  return data;
}

const loginForm = document.querySelector("#loginForm");
if (loginForm) {
  loginForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const message = document.querySelector("#message");
    const button = loginForm.querySelector("button[type='submit']");
    button.disabled = true;
    button.textContent = "Logging in...";
    try {
      const result = await sendAuthRequest("login", {
        email: document.querySelector("#email").value.trim(),
        password: document.querySelector("#password").value
      });
      sessionStorage.setItem("streamixToken", result.token);
      sessionStorage.setItem("streamixUser", JSON.stringify({
        id: result.userId, name: result.name, email: result.email, role: result.role
      }));
      window.location.href = "/home.html";
    } catch (error) {
      showMessage(message, error.message);
    } finally {
      button.disabled = false;
      button.textContent = "Log in";
    }
  });
}

const registerForm = document.querySelector("#registerForm");
if (registerForm) {
  registerForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const message = document.querySelector("#message");
    const button = registerForm.querySelector("button[type='submit']");
    button.disabled = true;
    button.textContent = "Creating account...";
    try {
      const result = await sendAuthRequest("register", {
        name: document.querySelector("#name").value.trim(),
        email: document.querySelector("#email").value.trim(),
        password: document.querySelector("#password").value
      });
      sessionStorage.setItem("streamixToken", result.token);
      sessionStorage.setItem("streamixUser", JSON.stringify({
        id: result.userId, name: result.name, email: result.email, role: result.role
      }));
      window.location.href = "/home.html";
    } catch (error) {
      showMessage(message, error.message);
    } finally {
      button.disabled = false;
      button.textContent = "Create account";
    }
  });
}
