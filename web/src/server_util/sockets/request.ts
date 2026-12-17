import {RequestType} from "./request_type.js";

export interface Request {
    readonly requestType: RequestType;
    readonly content: string | null;
}