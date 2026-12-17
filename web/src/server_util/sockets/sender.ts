import {serverIsReady} from "../server_util.js";
import {handleChatSocket} from "./util.js";
import {RequestType} from "./request_type.js";
import {Request} from "./request.js";

const socket = new WebSocket("/ws");

export async function openConnection() {
    await sendMessage({
        requestType: RequestType.OPEN,
        content: null
    });
}


export async function sendMessage(toSend: Request) {
    if (!await serverIsReady()) return;
    const messageQueue: Request[] = [];
    handleChatSocket(socket, () => drainQueue(messageQueue, socket));
    sendMessageToServer(toSend);

    function sendMessageToServer(message: Request) {
        if (socket.readyState === WebSocket.OPEN) {
            socket.send(JSON.stringify(message));
        } else if (socket.readyState === WebSocket.CONNECTING) {
            messageQueue.push(message);
        } else {
            console.error("WebSocket is closed. Cannot send.");
        }
    }
}

function drainQueue(messageQueue: Request[], socket: WebSocket) {
    while (messageQueue.length > 0) {
        const data = messageQueue.shift();
        if (data == undefined) return;
        const json = JSON.stringify(data);
        socket.send(json);
    }
}