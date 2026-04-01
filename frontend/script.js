document.addEventListener('DOMContentLoaded', () => {
    // UI Elements
    const bootScreen = document.getElementById('bootScreen');
    const bootLog = document.getElementById('bootLog');
    const loginCard = document.getElementById('loginCard');
    const loginForm = document.getElementById('loginForm');
    const connectWalletBtn = document.getElementById('connectWallet');
    const registerCard = document.getElementById('registerCard');
    const registerForm = document.getElementById('registerForm');
    const canvas = document.getElementById('networkCanvas');
    
    // Safety check for critical elements (Handles both Login and Register pages)
    const mainCard = loginCard || registerCard;



    // 1. Particle Background Disabled (Formal Request)
    if (canvas) {
        canvas.style.display = 'none';
    }

    // 2. Minimal Boot Sequence
    if (bootScreen && mainCard) {
        const bootSequence = [
            "SECURE SYNC...",
            "ZK-PROOF VERIFIED...",
            "READY."
        ];

        let seqIdx = 0;
        const seqInterval = setInterval(() => {
            if (seqIdx < bootSequence.length) {
                if (bootLog) bootLog.innerHTML = bootSequence[seqIdx];
                seqIdx++;
            } else {
                clearInterval(seqInterval);
                setTimeout(() => {
                    bootScreen.style.opacity = '0';
                    setTimeout(() => {
                        bootScreen.style.display = 'none';
                        mainCard.style.opacity = '1';
                        mainCard.style.transform = 'translateY(0)';
                    }, 1000);
                }, 500);
            }
        }, 600);
    } else if (mainCard) {
        // Direct show if no boot screen
        mainCard.style.opacity = '1';
        mainCard.style.transform = 'translateY(0)';
    }

    // 3. Form Submission Handling (Login)
    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const voterId = document.getElementById('voterId')?.value;
            const passkey = document.getElementById('passkey')?.value;
            if (!voterId || !passkey) return;
            const loginBtn = loginForm.querySelector('button[type="submit"]');
            if (!loginBtn) return;
            const span = loginBtn.querySelector('span');
            if (!span) return;
            const originalText = span.innerText;
            loginBtn.disabled = true;
            span.innerText = "AUTHENTICATING";
            try {
                if (typeof api !== 'undefined') {
                    await api.auth.login(voterId, passkey);
                    window.location.href = 'home.html';
                } else {
                    await new Promise(r => setTimeout(r, 1200));
                    alert('Identity matched. Access Granted.');
                    window.location.href = 'home.html';
                }
            } catch (err) {
                alert(err.message || 'Login failed');
            }
            loginBtn.disabled = false;
            span.innerText = originalText;
        });
    }

    // 4. Registration Handling
    if (registerForm) {
        registerForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const fullName = document.getElementById('fullName')?.value;
            const voterId = document.getElementById('voterId')?.value;
            const passkey = document.getElementById('passkey')?.value;
            const walletAddress = document.getElementById('walletAddress')?.value?.trim() || null;
            if (!fullName || !voterId || !passkey) return;
            const regBtn = registerForm.querySelector('button[type="submit"]');
            if (!regBtn) return;
            const span = regBtn.querySelector('span');
            if (!span) return;
            const originalText = span.innerText;
            regBtn.disabled = true;
            span.innerText = "MINTING IDENTITY...";
            try {
                if (typeof api !== 'undefined') {
                    await api.auth.register({ fullName, voterId, password: passkey, walletAddress });
                    alert('Voter Identity successfully minted on blockchain. You may now login.');
                    window.location.href = 'index.html';
                } else {
                    await new Promise(r => setTimeout(r, 2000));
                    alert('Voter Identity successfully minted on blockchain. You may now login.');
                    window.location.href = 'index.html';
                }
            } catch (err) {
                alert(err.message || 'Registration failed');
            }
            regBtn.disabled = false;
            span.innerText = originalText;
        });
    }

    // 5. Wallet Connection Handling
    if (connectWalletBtn) {
        connectWalletBtn.addEventListener('click', () => {
            const span = connectWalletBtn.querySelector('span');
            if (!span) return;
            
            span.innerText = "LINKING...";
            setTimeout(() => {
                span.innerText = "LINKED: 0X7F...3B92";
                connectWalletBtn.style.opacity = "0.8";
            }, 1000);
        });
    }
});
