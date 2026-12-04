async function sendMessage(event: SubmitEvent) {
    event.preventDefault();
    const toSend = getInputs();
    if (toSend == null) return console.error("inputBox not found or not a textarea");
    try {
        const socket = new WebSocket("ws://localhost:8080/chat");
        const messageQueue: string[] = [];

        socket.onopen = () => {
            console.log("Connected");

            while (messageQueue.length > 0) {
                const data = messageQueue.shift();
                if (data == undefined) return console.error("Message was empty");
                socket.send(data);
            }
        };

        socket.onmessage = (event) => {
            console.log("Received:", event.data);
        };

        socket.onclose = () => {
            console.log("Disconnected");
        };

        socket.onerror = (error) => {
            console.error("WebSocket error:", error);
        };
        sendMessage(toSend)

        function sendMessage(message: string) {
            if (socket.readyState === WebSocket.OPEN) {
                socket.send(message);
            } else if (socket.readyState === WebSocket.CONNECTING) {
                messageQueue.push(message);
            } else {
                console.error("WebSocket is closed. Cannot send.");
            }
        }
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
        return alert("bug :(");
    }
    form.addEventListener("submit", sendMessage);
}


attachNotification();