
const songForm = document.getElementById("songForm");
const message = document.getElementById("message");

songForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const title = document.getElementById("songName").value.trim();
    const artist = document.getElementById("artistName").value.trim();
    const album = document.getElementById("albumName").value.trim();

    const cover = document.getElementById("coverImage").files[0];
    const audio = document.getElementById("audioFile").files[0];

    if (!audio) {
        message.textContent = "Please select an audio file.";
        return;
    }

    const formData = new FormData();

    formData.append("title", title);
    formData.append("artist", artist);
    formData.append("album", album);
    formData.append("audio", audio);

    if (cover) {
        formData.append("cover", cover);
    }

    try {
        message.textContent = "Uploading song...";

        const token = localStorage.getItem("token");

        const response = await fetch("/api/admin/songs", {
            method: "POST",
            headers: token
                ? { "Authorization": "Bearer " + token }
                : {},
            body: formData
        });

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || "Upload failed");
        }

        message.textContent = "Song uploaded successfully!";

        songForm.reset();

    } catch (error) {
        console.error("Upload error:", error);
        message.textContent = "Upload failed: " + error.message;
    }
});
