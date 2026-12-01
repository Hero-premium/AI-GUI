async function sendMessage(event: SubmitEvent) {
    event.preventDefault();
    const toSend = getInputs();
    if (toSend == null) {
        console.error("inputBox not found or not a textarea");
        return;
    }
    if (toSend == null) return console.error("inputBox not found or not a textarea");
    try {
        const res = await fetch("http://localhost:8080/chat", {
            method: "POST",
            headers: {"Content-Type": "text/plain"},
            body: toSend,
        });
        if (!res.ok) alert("something went wrong " + res.status);
    } catch (e) {
        console.error(e);
        if (e instanceof TypeError) alert("couldn't connect to the server, sure it's up?");
    }
}

function getInputs(): string | null {
    const inputBox = document.getElementById("inputBox");
    if (!(inputBox instanceof HTMLTextAreaElement)) return null;
    const toSend = inputBox.value;
    inputBox.value = "";
    return toSend;
}

function attachNotification() {
    const form = document.getElementById("message-form");
    if (form == null) {
        console.error("message form not found.");
        alert("bug :(");
        return;
    }
    form.addEventListener("submit", sendMessage);
}


attachNotification();