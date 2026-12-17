import {MessageType} from "./message_type.js";

export interface Message {
    messageType: MessageType;
    message: string;
    toolName: string | null;
    error: string | null;
}