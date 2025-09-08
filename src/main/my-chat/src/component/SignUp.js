import React, { useState } from "react";
import axios from "axios";
axios.defaults.withCredentials = true; // ✅ 모든 요청에 쿠키 포함

function SignUp() {
    const [form, setForm] = useState({
        username: "",
        password: "",
        nickname: ""
    });

    const [message, setMessage] = useState("");

    // 입력값 변경 핸들러
    const handleChange = (e) => {
        setForm({
            ...form,
            [e.target.name]: e.target.value
        });
    };


    // 폼 제출 핸들러
    const handleSubmit = async (e) => {
        e.preventDefault(); // 브라우저 기본 동작 막기

        try {
            const response = await fetch("https://localhost:8443/api/signUp", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify(form),
                credentials: "include" // 쿠키/세션 포함
            });

            if (!response.ok) throw new Error(`HTTP ${response.status}`);

            const data = await response.json();
            console.log("회원가입 성공", data);
            setMessage(data.success ? "회원가입 성공!" : data.message || "회원가입 실패");
        } catch (err) {
            console.error("회원가입 실패", err);
            setMessage("서버 오류가 발생했습니다.");
        }
    };




    return (
        <div>
            <h2>회원가입</h2>
            <form onSubmit={handleSubmit}>
                <div>
                    <label>아이디: </label>
                    <input
                        type="text"
                        name="username"
                        value={form.username}
                        onChange={handleChange}
                        required
                    />
                </div>
                <div>
                    <label>비밀번호: </label>
                    <input
                        type="password"
                        name="password"
                        value={form.password}
                        onChange={handleChange}
                        required
                    />
                </div>
                <div>
                    <label>닉네임: </label>
                    <input
                        type="text"
                        name="nickname"
                        value={form.nickname}
                        onChange={handleChange}
                        required
                    />
                </div>
                <button type="submit">회원가입</button>
            </form>
            <p>{message}</p>
        </div>
    );
}

export default SignUp;
