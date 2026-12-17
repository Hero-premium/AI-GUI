import {displayMessage} from "../../message_display/message_displayer.js";
import {Message} from "../../message_display/message.js";


export function handleChatSocket(socket: WebSocket, onOpen: (() => void) | null) {
    socket.onopen = () => {
        console.log("Connected");
        if (onOpen != null) onOpen();
    };

    socket.onmessage = (event) => {
        console.log("Received message", event.data);
        const parse = JSON.parse(event.data) as Message;
        if (parse.error != null) console.error(parse.error);
        if (parse.message != null) displayMessage(parse);
    };

    socket.onclose = () => {
        console.log("Disconnected");
    };

    socket.onerror = (error) => {
        console.error("WebSocket error:", error);
    };
}



