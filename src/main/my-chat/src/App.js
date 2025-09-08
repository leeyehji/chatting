import React, { useState } from "react";
import './App.css';
import { useNavigate } from "react-router-dom";


function App() {
  const [userId, setUserId] = useState("");
  const [loggedIn, setLoggedIn] = useState(false);
  const [password, setPassword] = useState("");
  const [nickname, setNickname] = useState("");
  const navigate = useNavigate();

  const handleLogin = async (e) => {
    e.preventDefault();

    if (userId.trim() === "" || password.trim() === "") {
      alert("아이디와 비밀번호를 입력하세요");
      return;
    }

    try {
      const response = await fetch("https://localhost:8443/api/login", {
        method: "POST",
        credentials: "include",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ username: userId, password }),

      });

      if (response.ok) {
        const result = await response.json();
        if (result.success) {
          setNickname(result.nickname);
          setLoggedIn(true);
        } else {
          alert("로그인 실패: " + result.message);
        }
      } else {
        alert("서버 오류");
      }
    } catch (error) {
      alert("연결 실패: " + error.message);
    }
  };

  const openChatWindow = () => {
    navigate("/chat", { state: { nickname } }); // 닉네임 넘김
  };

  const goToSignUp = () => {
    window.location.href = "/signup";  // 회원가입 페이지 URL로 변경 가능
  };

  return (
      <div style={{padding: "20px"}}>
        {!loggedIn ? (
            <form onSubmit={handleLogin}>
              <h2>로그인</h2>
              <input
                  type="text"
                  placeholder="아이디 입력"
                  value={userId}
                  onChange={(e) => setUserId(e.target.value)}
              /><br/>
              <input
                  type="password"
                  placeholder="비밀번호 입력"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
              /><br/>
              <button type="submit" style={{marginLeft: "10px"}}>로그인</button>

              <button
                  type="button"
                  onClick={goToSignUp}
                  style={{marginLeft: "10px"}}
              >회원가입</button>

            </form>
        ) : (
            <>
              <h2>{nickname}님 환영합니다!</h2>
              <button onClick={openChatWindow}>채팅하기</button>
            </>
        )}
      </div>
  );
}

export default App;
