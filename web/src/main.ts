import {toAttach} from "./models_selector/model_selector.js";
import {displayMessage} from "./message_displayer.js";
import {Message} from "./message.js";
import {serverIsReady} from "./server_util/server_util.js";

export async function sendMessage(toSend: string) {
    if (!await serverIsReady()) return;
    const socket = new WebSocket("ws://localhost:8080/chat");
    const messageQueue: string[] = [];
    try {
        socket.onopen = () => {
            console.log("Connected");
            drainQueue(messageQueue, socket);
        };

        socket.onmessage = (event) => {
            displayMessage(JSON.parse(event.data) as Message);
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
    }
}

function drainQueue(messageQueue: string[], socket: WebSocket) {
    while (messageQueue.length > 0) {
        const data = messageQueue.shift();
        if (data == undefined) return;
        socket.send(data);
    }
}

async function onSubmit(event: SubmitEvent) {
    event.preventDefault();
    const toSend = getInputs();
    if (toSend == null) return console.error("inputBox not found or not a textarea");
    await sendMessage(toSend);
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
    form.addEventListener("submit", onSubmit);
}


async function attachListeners() {
    attachNotification();
    await toAttach();
}

await attachListeners();
