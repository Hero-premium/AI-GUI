import {toAttach} from "./models_selector/model_selector.js";
import {MessageType} from "./message_type.js";
import {Message} from "./message.js";
import {showServerDown} from "./util.js";


export function sendMessage(toSend: string) {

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
        showServerDown(e)
    }
}

function drainQueue(messageQueue: string[], socket: WebSocket) {
    while (messageQueue.length > 0) {
        const data = messageQueue.shift();
        if (data == undefined) return;
        socket.send(data);
    }
}

function displayMessage(message: Message) {
    if (message == undefined) return console.error("No message, check the json scheme from server!");
    switch (message.messageType) {
        case MessageType.AI:
            console.log(message.message);
            break;
        case MessageType.USER:
            console.log(message.message);
            break;
        case MessageType.DONE_AI:
            console.log(message.message);
            break;
        case MessageType.TOOL:
            console.log(message.message);
            break;
        case MessageType.THINKING:
            console.log(message.message);
            break;
        case MessageType.DONE_THINKING:
            console.log(message.message);
            break;
        case MessageType.SYSTEM:
            console.log(message.message);
            break;
        default:
            console.error("unknown type " + message.messageType + " in message " + message.message);
    }
}

async function onSubmit(event: SubmitEvent) {
    event.preventDefault();
    const toSend = getInputs();
    if (toSend == null) return console.error("inputBox not found or not a textarea");
    sendMessage(toSend);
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


attachNotification();
toAttach();