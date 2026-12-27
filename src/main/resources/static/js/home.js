async function loadProfile() {
  const token = sessionStorage.getItem("streamixToken");
  if (!token) {
    window.location.href = "/login.html";
    return;
  }

  try {
    const response = await fetch("/api/users/me", {
      headers: { Authorization: `Bearer ${token}` }
    });
    if (response.status === 401 || response.status === 403) {
      sessionStorage.clear();
      window.location.href = "/login.html";
      return;
    }
    if (!response.ok) throw new Error("Could not load profile.");
    const user = await response.json();
    document.querySelector("#userName").textContent = user.name;
    document.querySelector("#profile").textContent =
      `Email: ${user.email} | Account role: ${user.role}`;
  } catch (error) {
    document.querySelector("#profile").textContent = error.message;
  }
}

document.querySelector("#logoutButton").addEventListener("click", () => {
  // JWT is stateless; removing the client token signs the user out on this device.
  sessionStorage.removeItem("streamixToken");
  sessionStorage.removeItem("streamixUser");
  window.location.href = "/login.html";
});

loadProfile();
