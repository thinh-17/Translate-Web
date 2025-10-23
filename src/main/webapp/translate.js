let currentAudio = null;

function updateCharCount() {
    const textarea = document.getElementById('sourceText');
    const count = document.getElementById('charCount');
    count.textContent = textarea.value.length;

    if (textarea.value.length > 4500) {
        count.style.color = '#f72585';
    } else if (textarea.value.length > 3000) {
        count.style.color = '#ffd60a';
    } else {
        count.style.color = 'rgba(255, 255, 255, 0.6)';
    }
}

function clearText() {
    const sourceText = document.getElementById('sourceText');
    const translatedText = document.getElementById('translatedText');

    sourceText.style.transition = 'opacity 0.3s';
    translatedText.style.transition = 'opacity 0.3s';

    sourceText.style.opacity = '0';
    translatedText.style.opacity = '0';

    setTimeout(() => {
        sourceText.value = '';
        translatedText.value = '';
        updateCharCount();
        sourceText.style.opacity = '1';
        translatedText.style.opacity = '1';
    }, 300);
}

function copyText() {
    const text = document.getElementById('translatedText').value;

    if (!text) {
        showNotification('⚠️ Không có văn bản để sao chép!', 'warning');
        return;
    }

    if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(text).then(() => {
            showNotification('✅ Đã sao chép văn bản!', 'success');
        }).catch(err => {
            console.error('Clipboard API failed:', err);
            fallbackCopyText(text);
        });
    } else {
        fallbackCopyText(text);
    }
}

function fallbackCopyText(text) {
    const textarea = document.getElementById('translatedText');
    textarea.select();
    textarea.setSelectionRange(0, 99999);

    try {
        document.execCommand('copy');
        showNotification('✅ Đã sao chép văn bản!', 'success');
    } catch (err) {
        showNotification('❌ Không thể sao chép văn bản!', 'error');
    }
}

async function speakText(textareaId, langCode) {
    const text = document.getElementById(textareaId).value;

    if (!text) {
        showNotification('⚠️ Không có văn bản để đọc!', 'warning');
        return;
    }

    if (currentAudio) {
        currentAudio.pause();
        currentAudio.currentTime = 0;
    }

    showNotification('🔊 Đang tải giọng đọc...', 'info');

    try {
        const response = await fetch('speak', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'
            },
            body: new URLSearchParams({
                'text': text,
                'lang': langCode
            })
        });

        if (!response.ok) {
            throw new Error(`Lỗi từ máy chủ: ${response.status} ${response.statusText}`);
        }

        const audioBlob = await response.blob();

        const audioUrl = URL.createObjectURL(audioBlob);

        currentAudio = new Audio(audioUrl);
        currentAudio.play();

        currentAudio.onended = () => {
            showNotification('✅ Đã đọc xong!', 'success');
            currentAudio = null;
            URL.revokeObjectURL(audioUrl);
        };

        currentAudio.onerror = () => {
            showNotification('❌ Lỗi khi phát file âm thanh!', 'error');
            currentAudio = null;
            URL.revokeObjectURL(audioUrl);
        };

    } catch (err) {
        console.error('Lỗi khi gọi API Text-to-Speech:', err);
        showNotification('❌ Lỗi khi tải giọng đọc!', 'error');
    }
}

function swapLanguages() {
    const sourceLangSelect = document.getElementById('sourceLang');
    const targetLangSelect = document.getElementById('targetLang');

    if (sourceLangSelect.value === 'auto') {
        showNotification('⚠️ Không thể hoán đổi khi ngôn ngữ nguồn là "Tự động phát hiện"!', 'warning');
        return;
    }

    sourceLangSelect.style.transform = 'scale(0.95)';
    targetLangSelect.style.transform = 'scale(0.95)';

    setTimeout(() => {
        const tempLang = sourceLangSelect.value;
        sourceLangSelect.value = targetLangSelect.value;
        targetLangSelect.value = tempLang;

        const sourceText = document.getElementById('sourceText');
        const translatedText = document.getElementById('translatedText');
        const tempText = sourceText.value;
        sourceText.value = translatedText.value;
        translatedText.value = tempText;

        updateCharCount();

        sourceLangSelect.style.transform = 'scale(1)';
        targetLangSelect.style.transform = 'scale(1)';
    }, 150);
}

function showNotification(message, type = 'info') {
    const existingNotif = document.querySelector('.notification');
    if (existingNotif) {
        existingNotif.remove();
    }

    const notification = document.createElement('div');
    notification.className = `notification notification-${type}`;
    notification.textContent = message;

    document.body.appendChild(notification);

    setTimeout(() => {
        notification.style.animation = 'slideOutRight 0.4s cubic-bezier(0.68, -0.55, 0.265, 1.55)';
        setTimeout(() => notification.remove(), 400);
    }, 3000);
}

document.addEventListener('DOMContentLoaded', function() {
    updateCharCount();

    const textareas = document.querySelectorAll('textarea');
    textareas.forEach(textarea => {
        textarea.style.transition = 'all 0.3s ease';
    });

    const form = document.querySelector('.translate-card');
    if (form) {
        form.addEventListener('submit', function(e) {
            const btn = document.getElementById('translateBtn');
            const sourceText = document.getElementById('sourceText').value;

            if (!sourceText.trim()) {
                e.preventDefault();
                showNotification('⚠️ Vui lòng nhập văn bản cần dịch!', 'warning');
                return;
            }

            btn.disabled = true;
            btn.innerHTML = '⏳ Đang dịch...';
            btn.style.opacity = '0.7';
        });
    }
});
document.addEventListener('keydown', function(e) {
    if ((e.ctrlKey || e.metaKey) && e.key === 'Enter') {
        e.preventDefault();
        document.querySelector('.translate-btn').click();
    }

    if ((e.ctrlKey || e.metaKey) && e.key === 'k') {
        e.preventDefault();
        clearText();
    }

    if ((e.ctrlKey || e.metaKey) && e.key === 'd') {
        e.preventDefault();
        copyText();
    }
});