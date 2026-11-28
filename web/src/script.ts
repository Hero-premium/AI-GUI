async function showNotification(event: SubmitEvent) {
    event.preventDefault();
    const toSend = getInputs();
    if (toSend == null) {
        console.error("inputBox not found or not a textarea");
        return;
    }
    try {
        const res = await fetch("http://localhost:8080/chat", {
            method: "POST",
            headers: {"Content-Type": "text/plain"},
            body: toSend,
        });

        if (!res.ok) {
            alert("something went wrong" + res.status);
            return;
        }
    } catch (e) {
        console.error(e);
        if (e instanceof TypeError) {
            alert("couldn't connect to the server, sure it's up?");
        }
    }
}

function getInputs(): string | null {
    const inputBox = document.getElementById("inputBox");
    let toSend = null;
    if (!(inputBox instanceof HTMLTextAreaElement)) {
        return toSend;
    } else {
        toSend = inputBox.value;
        inputBox.value = "";
    }
    return toSend;
}

function attachNotification() {
    const form = document.getElementById("message-form");
    if (form == null) {
        console.error("message form not found.");
        alert("bug :(");
        return;
    }
    form.addEventListener("submit", showNotification);
}


attachNotification();