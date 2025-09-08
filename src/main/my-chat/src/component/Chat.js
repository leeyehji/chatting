import React, { useState, useEffect } from "react";
import { useLocation } from "react-router-dom";

function Chat() {

    const location = useLocation();
    const nickname = location.state?.nickname || "알 수 없음";

    const [messages, setMessages] = useState([]);
    const [input, setInput] = useState("");
    const [socket, setSocket] = useState(null);

    useEffect(() => {
        // 쿠키에서 JWT 가져오기
        const token = document.cookie
            .split("; ")
            .find(row => row.startsWith("accessToken="))
            ?.split("=")[1];

        if (!token) return;

        // WebSocket 연결
        const ws = new WebSocket(`ws://localhost:8080/ws/conn?token=${token}`);

        ws.onopen = () => {
            console.log("✅ WebSocket 연결 성공");
            // 입장 메시지 전송 예시
            ws.send(JSON.stringify({ messageType: "JOIN", chatRoomId: 1, message: nickname + "님 입장" }));
        };

        ws.onmessage = (event) => {
            const data = JSON.parse(event.data);
            setMessages((prev) => [...prev, data.message]);
        };

        ws.onclose = () => console.log("❌ WebSocket 연결 종료");

        setSocket(ws);

        // cleanup: 컴포넌트 언마운트 시 연결 종료
        return () => ws.close();
    }, [nickname]); // nickname이 바뀌면 다시 연결

    const sendMessage = () => {
        if (!socket || input.trim() === "") return;

        const msg = {
            messageType: "TALK",
            chatRoomId: 1,
            message: input,
        };

        socket.send(JSON.stringify(msg));
        setInput("");
    };

    return (
        <div style={{ padding: "10px" }}>
            <h3>{nickname}님의 채팅방</h3>
            <div
                style={{
                    border: "1px solid #ccc",
                    height: "400px",
                    overflowY: "auto",
                    padding: "5px",
                    marginBottom: "10px",
                }}
            >
                {messages.map((msg, i) => (
                    <div key={i} style={{ marginBottom: "5px" }}>
                        {msg}
                    </div>
                ))}
            </div>
            <input
                type="text"
                placeholder="메시지 입력"
                value={input}
                onChange={(e) => setInput(e.target.value)}
                onKeyDown={(e) => e.key === "Enter" && sendMessage()}
                style={{ width: "80%" }}
            />
            <button onClick={sendMessage} style={{ width: "18%", marginLeft: "2%" }}>
                보내기
            </button>
        </div>
    );
}

export default Chat;
