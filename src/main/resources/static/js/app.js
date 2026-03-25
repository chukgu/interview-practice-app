document.addEventListener('DOMContentLoaded', () => {
    // Elements
    const setupSection = document.getElementById('setupSection');
    const sessionInfo = document.getElementById('sessionInfo');
    const startBtn = document.getElementById('startBtn');
    const endBtn = document.getElementById('endBtn');
    const candidateNameInput = document.getElementById('candidateName');
    const displayCandidateName = document.getElementById('displayCandidateName');
    const displaySessionId = document.getElementById('displaySessionId');
    const chatSubtitle = document.getElementById('chatSubtitle');
    const chatHistory = document.getElementById('chatHistory');
    const chatInputContainer = document.getElementById('chatInputContainer');
    const answerInput = document.getElementById('answerInput');
    const submitBtn = document.getElementById('submitAnswerBtn');
    const nextQuestionBtn = document.getElementById('nextQuestionBtn');
    const showBestAnswerBtn = document.getElementById('showBestAnswerBtn');
    const regenerateBestAnswerBtn = document.getElementById('regenerateBestAnswerBtn');
    const showAnswerGuideBtn = document.getElementById('showAnswerGuideBtn');
    const deleteQuestionBtn = document.getElementById('deleteQuestionBtn');
    const switchCategoryBtn = document.getElementById('switchCategoryBtn');
    const nextQuestionLevel = document.getElementById('nextQuestionLevel');
    const loadingOverlay = document.getElementById('loadingOverlay');
    const refreshQuestionListBtn = document.getElementById('refreshQuestionListBtn');
    const questionListContainer = document.getElementById('questionListContainer');
    const questionListMeta = document.getElementById('questionListMeta');
    const questionTopicFilter = document.getElementById('questionTopicFilter');
    const questionLevelFilter = document.getElementById('questionLevelFilter');
    const questionKeywordFilter = document.getElementById('questionKeywordFilter');
    const clearQuestionFilterBtn = document.getElementById('clearQuestionFilterBtn');
    const trackTechBtn = document.getElementById('trackTechBtn');
    const trackIntroBtn = document.getElementById('trackIntroBtn');

    // State
    let currentSessionId = null;
    let currentQuestionId = null;
    let allQuestions = [];
    let askedQuestionIds = new Set();
    let currentInterviewTrack = 'tech';
    const SELF_INTRO_TOPIC = '자기소개';
    const debouncedApplyQuestionFilters = debounce(applyQuestionFilters, 200);

    // Event Listeners
    startBtn.addEventListener('click', startInterview);
    endBtn.addEventListener('click', endSessionLocally);
    
    answerInput.addEventListener('input', () => {
        submitBtn.disabled = answerInput.value.trim().length === 0;
    });

    answerInput.addEventListener('keydown', (e) => {
        if ((e.ctrlKey || e.metaKey) && e.key === 'Enter') {
            if (!submitBtn.disabled) submitAnswer();
        }
    });

    submitBtn.addEventListener('click', submitAnswer);
    nextQuestionBtn.addEventListener('click', nextQuestion);
    showBestAnswerBtn.addEventListener('click', revealBestAnswer);
    regenerateBestAnswerBtn.addEventListener('click', regenerateBestAnswer);
    showAnswerGuideBtn.addEventListener('click', revealAnswerGuide);
    deleteQuestionBtn.addEventListener('click', deleteCurrentQuestion);
    switchCategoryBtn.addEventListener('click', switchCategory);
    refreshQuestionListBtn.addEventListener('click', loadQuestionList);
    questionListContainer.addEventListener('click', handleQuestionListClick);
    chatHistory.addEventListener('click', handleChatHistoryClick);
    questionTopicFilter.addEventListener('change', applyQuestionFilters);
    questionLevelFilter.addEventListener('change', applyQuestionFilters);
    questionKeywordFilter.addEventListener('input', debouncedApplyQuestionFilters);
    clearQuestionFilterBtn.addEventListener('click', clearQuestionFilters);
    trackTechBtn.addEventListener('click', () => handleTrackSelection('tech'));
    trackIntroBtn.addEventListener('click', () => handleTrackSelection('intro'));

    syncInterviewTrackButtons();
    loadQuestionList();

    async function startInterview() {
        const name = candidateNameInput.value.trim() || 'Developer';
        
        try {
            setLoading(true);
            const res = await fetch(`/api/interviews/start?candidateName=${encodeURIComponent(name)}`, {
                method: 'POST'
            });
            
            if (!res.ok) throw new Error('Failed to start interview');
            
            const data = await res.json();
            
            // Update UI State
            currentSessionId = data.sessionId;
            displayCandidateName.textContent = name;
            displaySessionId.textContent = currentSessionId;
            
            setupSection.classList.add('hidden');
            sessionInfo.classList.remove('hidden');
            chatInputContainer.classList.remove('hidden');
            
            chatSubtitle.textContent = `Session ID: ${currentSessionId} | Active`;
            chatHistory.innerHTML = ''; // Clear welcome message

            await loadAskedQuestionIds();
            // Add first question
            appendQuestion(data.firstQuestion);
            setTimeout(() => answerInput.focus(), 100);

        } catch (error) {
            console.error(error);
            alert('Error starting interview. Is the backend running?');
        } finally {
            setLoading(false);
        }
    }

    async function submitAnswer() {
        const content = answerInput.value.trim();
        if (!content || !currentSessionId) return;

        // Add candidate answer to UI immediately
        appendAnswer(content);
        answerInput.value = '';
        submitBtn.disabled = true;

        try {
            setLoading(true);
            // Hide input while waiting
            chatInputContainer.style.opacity = '0.5';
            chatInputContainer.style.pointerEvents = 'none';

            const res = await fetch(`/api/interviews/${currentSessionId}/answer`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    content,
                    keepDifficulty: true
                })
            });

            if (!res.ok) throw new Error('Failed to submit answer');

            const data = await res.json();

            // Append feedback
            appendFeedback(data.feedback, data.passed);

            if (data.finished) {
                endSessionLocally("Interview Completed!");
            } else if (data.nextQuestion) {
                setTimeout(() => {
                    appendQuestion(data.nextQuestion);
                    scrollToBottom();
                }, 800);
            }

        } catch (error) {
            console.error(error);
            appendFeedback("Error communicating with server. Please try again.", false);
        } finally {
            setLoading(false);
            chatInputContainer.style.opacity = '1';
            chatInputContainer.style.pointerEvents = 'auto';
            answerInput.focus();
            scrollToBottom();
        }
    }

    async function nextQuestion() {
        if (!currentSessionId) return;

        try {
            setLoading(true);
            chatInputContainer.style.opacity = '0.5';
            chatInputContainer.style.pointerEvents = 'none';

            const selectedLevel = Number(nextQuestionLevel ? nextQuestionLevel.value : '1');
            const candidate = chooseNextQuestionForTrack(selectedLevel);

            if (!candidate) {
                appendSystemNotice('현재 면접 유형에서 남은 질문이 없습니다.');
            } else {
                const candidateLevel = Number(candidate.difficultyLevel);
                const notice = candidateLevel === selectedLevel
                    ? `레벨 ${candidateLevel} 질문으로 이동했습니다.`
                    : `레벨 ${selectedLevel} 질문을 모두 진행해 레벨 ${candidateLevel}로 자동 전환했습니다.`;
                await selectQuestionForCurrentSession(candidate.questionId, notice);
            }
        } catch (error) {
            console.error(error);
            appendSystemNotice('다음 질문 이동에 실패했습니다. 잠시 후 다시 시도해주세요.');
        } finally {
            setLoading(false);
            chatInputContainer.style.opacity = '1';
            chatInputContainer.style.pointerEvents = 'auto';
        }
    }

    async function revealAnswerGuide() {
        if (!currentSessionId) return;

        try {
            setLoading(true);
            const res = await fetch(`/api/interviews/${currentSessionId}/answer-guide`, {
                method: 'GET'
            });

            if (!res.ok) throw new Error('Failed to get answer guide');

            const data = await res.json();
            appendAnswerGuide(data.answerGuide, data.topic);
            scrollToBottom();
        } catch (error) {
            console.error(error);
            appendSystemNotice('답변 가이드를 가져오지 못했습니다. 잠시 후 다시 시도해주세요.');
        } finally {
            setLoading(false);
            answerInput.focus();
        }
    }

    async function revealBestAnswer() {
        if (!currentSessionId) return;

        try {
            setLoading(true);
            const res = await fetch(`/api/interviews/${currentSessionId}/best-answer`, {
                method: 'GET'
            });

            if (!res.ok) throw new Error('Failed to get best answer');

            const data = await res.json();
            appendBestAnswer(data.bestAnswer, data.topic);
            scrollToBottom();
        } catch (error) {
            console.error(error);
            appendSystemNotice('Best 답변을 가져오지 못했습니다. 잠시 후 다시 시도해주세요.');
        } finally {
            setLoading(false);
            answerInput.focus();
        }
    }

    async function regenerateBestAnswer() {
        if (!currentSessionId) return;

        try {
            setLoading(true);
            const res = await fetch(`/api/interviews/${currentSessionId}/best-answer/regenerate`, {
                method: 'POST'
            });

            if (!res.ok) throw new Error('Failed to regenerate best answer');

            const data = await res.json();
            appendSystemNotice('Best 답변을 재생성해서 저장했습니다.');
            appendBestAnswer(data.bestAnswer, data.topic);
            scrollToBottom();
        } catch (error) {
            console.error(error);
            appendSystemNotice('답변 재생성에 실패했습니다. 잠시 후 다시 시도해주세요.');
        } finally {
            setLoading(false);
            answerInput.focus();
        }
    }

    async function switchCategory() {
        if (!currentSessionId) return;

        try {
            setLoading(true);
            chatInputContainer.style.opacity = '0.5';
            chatInputContainer.style.pointerEvents = 'none';

            const res = await fetch(`/api/interviews/${currentSessionId}/switch-category`, {
                method: 'POST'
            });

            if (!res.ok) throw new Error('Failed to switch category');

            const data = await res.json();
            appendSystemNotice(data.message || '카테고리가 변경되었습니다.');
            if (data.nextQuestion) {
                appendQuestion(data.nextQuestion);
            }
            scrollToBottom();
            answerInput.focus();
        } catch (error) {
            console.error(error);
            appendSystemNotice('카테고리 변경에 실패했습니다. 잠시 후 다시 시도해주세요.');
        } finally {
            setLoading(false);
            chatInputContainer.style.opacity = '1';
            chatInputContainer.style.pointerEvents = 'auto';
        }
    }

    async function deleteCurrentQuestion() {
        if (!currentSessionId || !currentQuestionId) {
            appendSystemNotice('삭제할 현재 질문이 없습니다.');
            return;
        }

        const confirmed = window.confirm('현재 질문을 삭제하시겠습니까? 삭제 후 앱을 다시 실행해도 복구되지 않습니다.');
        if (!confirmed) return;

        try {
            setLoading(true);
            chatInputContainer.style.opacity = '0.5';
            chatInputContainer.style.pointerEvents = 'none';

            const res = await fetch(`/api/interviews/${currentSessionId}/current-question`, {
                method: 'DELETE'
            });

            if (!res.ok) throw new Error('Failed to delete current question');

            const data = await res.json();
            appendSystemNotice(data.feedback || '질문을 삭제했습니다.');

            if (data.finished) {
                endSessionLocally("Interview Completed!");
            } else if (data.nextQuestion) {
                appendQuestion(data.nextQuestion);
            }

            await loadQuestionList();
            scrollToBottom();
            answerInput.focus();
        } catch (error) {
            console.error(error);
            appendSystemNotice('질문 삭제에 실패했습니다. 잠시 후 다시 시도해주세요.');
        } finally {
            setLoading(false);
            chatInputContainer.style.opacity = '1';
            chatInputContainer.style.pointerEvents = 'auto';
        }
    }

    async function loadQuestionList() {
        try {
            questionListMeta.textContent = '질문 목록을 불러오는 중...';
            const res = await fetch('/api/questions');
            if (!res.ok) throw new Error('Failed to load question list');

            const questions = await res.json();
            allQuestions = Array.isArray(questions) ? questions : [];
            updateTopicFilterOptions(getQuestionsByTrack(allQuestions));
            applyQuestionFilters();
        } catch (error) {
            console.error(error);
            allQuestions = [];
            updateTopicFilterOptions([]);
            questionListContainer.innerHTML = '<div class="manager-empty">질문 목록을 불러오지 못했습니다.</div>';
            questionListMeta.textContent = '목록 로드 실패';
        }
    }

    function renderQuestionList(questions) {
        if (!Array.isArray(questions) || questions.length === 0) {
            questionListContainer.innerHTML = '<div class="manager-empty">등록된 질문이 없습니다.</div>';
            return;
        }
        questionListContainer.innerHTML = questions.map(q => `
            <div class="question-item" data-question-id="${q.questionId}">
                <div class="question-item-top">
                    <div class="question-item-tags">
                        <span class="mini-tag">${escapeHTML(q.topic || 'N/A')}</span>
                        <span class="mini-tag">Lv ${q.difficultyLevel}</span>
                        ${askedQuestionIds.has(q.questionId)
                            ? '<span class="mini-tag asked-tag">질문됨</span>'
                            : ''}
                    </div>
                    <div class="question-item-actions">
                        <button
                            class="text-btn"
                            type="button"
                            data-action="select-question"
                            data-question-id="${q.questionId}"
                        >
                            선택
                        </button>
                        <button
                            class="text-btn danger manager-delete-btn"
                            type="button"
                            data-action="delete-question"
                            data-question-id="${q.questionId}"
                        >
                            삭제
                        </button>
                    </div>
                </div>
                <div class="question-item-content">${formatText(q.content || '')}</div>
            </div>
        `).join('');
    }

    function applyQuestionFilters() {
        const topic = (questionTopicFilter.value || '').trim();
        const level = Number(questionLevelFilter.value || 0);
        const keyword = (questionKeywordFilter.value || '').trim().toLowerCase();
        const trackScopedQuestions = getQuestionsByTrack(allQuestions);

        const filtered = trackScopedQuestions.filter(q => {
            const matchTopic = !topic || q.topic === topic;
            const matchLevel = !level || Number(q.difficultyLevel) === level;
            const matchKeyword = !keyword || (q.content || '').toLowerCase().includes(keyword);
            return matchTopic && matchLevel && matchKeyword;
        });

        renderQuestionList(filtered);
        const trackLabel = currentInterviewTrack === 'intro' ? '자기소개' : '기술면접';
        questionListMeta.textContent = `${trackLabel} 질문 ${trackScopedQuestions.length}개 중 ${filtered.length}개 표시`;
    }

    function clearQuestionFilters() {
        questionTopicFilter.value = '';
        questionLevelFilter.value = '';
        questionKeywordFilter.value = '';
        applyQuestionFilters();
    }

    function updateTopicFilterOptions(questions) {
        const selected = questionTopicFilter.value || '';
        const topics = Array.from(new Set(
            questions
                .map(q => (q.topic || '').trim())
                .filter(Boolean)
        )).sort((a, b) => a.localeCompare(b));

        const options = ['<option value="">전체 토픽</option>']
            .concat(topics.map(topic => `<option value="${escapeHTML(topic)}">${escapeHTML(topic)}</option>`))
            .join('');
        questionTopicFilter.innerHTML = options;

        if (selected && topics.includes(selected)) {
            questionTopicFilter.value = selected;
        } else {
            questionTopicFilter.value = '';
        }
    }

    function setInterviewTrack(track) {
        if (track !== 'tech' && track !== 'intro') {
            return false;
        }
        if (currentInterviewTrack === track) {
            return false;
        }

        currentInterviewTrack = track;
        syncInterviewTrackButtons();
        updateTopicFilterOptions(getQuestionsByTrack(allQuestions));
        applyQuestionFilters();
        return true;
    }

    function syncInterviewTrackButtons() {
        trackTechBtn.classList.toggle('active', currentInterviewTrack === 'tech');
        trackIntroBtn.classList.toggle('active', currentInterviewTrack === 'intro');
    }

    function getQuestionsByTrack(questions) {
        if (!Array.isArray(questions)) {
            return [];
        }
        if (currentInterviewTrack === 'intro') {
            return questions.filter(q => isSelfIntroTopic(q.topic));
        }
        return questions.filter(q => !isSelfIntroTopic(q.topic));
    }

    function isSelfIntroTopic(topic) {
        return (topic || '').trim() === SELF_INTRO_TOPIC;
    }

    function isQuestionInCurrentTrack(question) {
        if (!question) {
            return false;
        }
        return currentInterviewTrack === 'intro'
            ? isSelfIntroTopic(question.topic)
            : !isSelfIntroTopic(question.topic);
    }

    function chooseNextQuestionForTrack(selectedLevel) {
        const normalizedLevel = Number.isFinite(selectedLevel) ? selectedLevel : 1;
        const startLevel = Math.max(1, Math.min(3, normalizedLevel));
        const trackQuestions = getQuestionsByTrack(allQuestions);

        for (let level = startLevel; level <= 3; level++) {
            const unasked = trackQuestions.filter(q =>
                Number(q.difficultyLevel) === level && !askedQuestionIds.has(q.questionId)
            );
            if (unasked.length > 0) {
                return unasked[Math.floor(Math.random() * unasked.length)];
            }
        }
        return null;
    }

    async function loadAskedQuestionIds() {
        if (!currentSessionId) {
            askedQuestionIds = new Set();
            return;
        }

        try {
            const res = await fetch(`/api/interviews/${currentSessionId}/asked-question-ids`);
            if (!res.ok) throw new Error('Failed to load asked questions');

            const ids = await res.json();
            const normalized = Array.isArray(ids)
                ? ids.map(id => Number(id)).filter(Number.isFinite)
                : [];
            askedQuestionIds = new Set(normalized);
            applyQuestionFilters();
        } catch (error) {
            console.error(error);
            askedQuestionIds = new Set();
        }
    }

    function debounce(fn, delayMs) {
        let timeoutId = null;
        return (...args) => {
            if (timeoutId) {
                clearTimeout(timeoutId);
            }
            timeoutId = setTimeout(() => fn(...args), delayMs);
        };
    }

    async function handleQuestionListClick(event) {
        const button = event.target.closest('button[data-action]');
        if (!button) return;

        const questionId = Number(button.dataset.questionId);
        if (!questionId) return;

        if (button.dataset.action === 'select-question') {
            await selectQuestionForCurrentSession(questionId);
            return;
        }

        const confirmed = window.confirm('이 질문을 삭제하시겠습니까? 삭제 후 앱을 다시 실행해도 복구되지 않습니다.');
        if (!confirmed) return;

        try {
            button.disabled = true;
            const res = await fetch(`/api/questions/${questionId}`, { method: 'DELETE' });
            if (!res.ok) throw new Error('Failed to delete question');

            const data = await res.json();
            appendSystemNotice(data.message || '질문을 삭제했습니다.');
            await loadQuestionList();
            await syncCurrentQuestionIfSessionActive();
        } catch (error) {
            console.error(error);
            alert('질문 삭제에 실패했습니다. 잠시 후 다시 시도해주세요.');
        } finally {
            button.disabled = false;
        }
    }

    async function handleChatHistoryClick(event) {
        const editButton = event.target.closest('button[data-action="toggle-best-answer-edit"]');
        if (editButton) {
            const message = editButton.closest('.best-answer-message');
            if (!message) return;
            const isEditing = message.dataset.editing === 'true';
            setBestAnswerEditMode(message, !isEditing);
            return;
        }

        const saveButton = event.target.closest('button[data-action="save-best-answer-chat"]');
        if (!saveButton) return;

        const questionId = Number(saveButton.dataset.questionId);
        if (!questionId) return;

        const message = saveButton.closest('.best-answer-message');
        if (!message) return;
        const editor = message.querySelector(`textarea[data-best-answer-editor="${questionId}"]`);
        if (!editor) return;
        await saveBestAnswer(questionId, editor.value, saveButton, message);
    }

    async function saveBestAnswer(questionId, bestAnswer, button, message) {
        try {
            button.disabled = true;
            const res = await fetch(`/api/questions/${questionId}/best-answer`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ bestAnswer })
            });
            if (!res.ok) throw new Error('Failed to save best answer');

            const updated = await res.json();
            allQuestions = allQuestions.map(q =>
                q.questionId === questionId ? { ...q, bestAnswer: updated.bestAnswer || '' } : q
            );
            if (message) {
                const preview = message.querySelector('.best-answer-preview');
                const editor = message.querySelector(`textarea[data-best-answer-editor="${questionId}"]`);
                if (preview) preview.innerHTML = formatText(updated.bestAnswer || '');
                if (editor) editor.value = updated.bestAnswer || '';
                setBestAnswerEditMode(message, false);
            }
            appendSystemNotice('질문 답변을 저장했습니다.');
            applyQuestionFilters();
        } catch (error) {
            console.error(error);
            appendSystemNotice('질문 답변 저장에 실패했습니다. 잠시 후 다시 시도해주세요.');
        } finally {
            button.disabled = false;
        }
    }

    function setBestAnswerEditMode(message, editable) {
        message.dataset.editing = editable ? 'true' : 'false';
        const editorWrap = message.querySelector('.best-answer-editor');
        const previewWrap = message.querySelector('.best-answer-preview-wrap');
        const editButton = message.querySelector('button[data-action="toggle-best-answer-edit"]');
        const saveButton = message.querySelector('button[data-action="save-best-answer-chat"]');
        const editor = message.querySelector('.best-answer-editor-input');
        if (previewWrap) {
            previewWrap.classList.toggle('hidden', editable);
        }
        if (editorWrap) {
            editorWrap.classList.toggle('hidden', !editable);
        }
        if (saveButton) {
            saveButton.disabled = !editable;
        }
        if (editButton) {
            editButton.textContent = editable ? '수정 취소' : '답변 수정';
        }
        if (editable && editor) {
            editor.focus();
            editor.selectionStart = editor.value.length;
            editor.selectionEnd = editor.value.length;
        }
    }

    async function handleTrackSelection(track) {
        const changed = setInterviewTrack(track);
        if (!changed || !currentSessionId) {
            return;
        }

        const candidates = getQuestionsByTrack(allQuestions);
        if (candidates.length === 0) {
            appendSystemNotice('선택한 면접 유형에 해당하는 질문이 없습니다.');
            return;
        }

        const next = candidates[Math.floor(Math.random() * candidates.length)];
        await selectQuestionForCurrentSession(next.questionId, '면접 유형 변경에 맞춰 질문을 전환했습니다.');
    }

    async function selectQuestionForCurrentSession(questionId, noticeText = '선택한 질문으로 전환했습니다.') {
        if (!currentSessionId) {
            appendSystemNotice('세션 시작 후 질문을 선택할 수 있습니다.');
            return;
        }

        const selected = allQuestions.find(q => Number(q.questionId) === Number(questionId));
        if (!selected || !isQuestionInCurrentTrack(selected)) {
            appendSystemNotice('현재 선택된 면접 유형에 속한 질문만 선택할 수 있습니다.');
            return;
        }

        try {
            setLoading(true);
            const res = await fetch(`/api/interviews/${currentSessionId}/current-question?questionId=${questionId}`, {
                method: 'PUT'
            });

            if (!res.ok) throw new Error('Failed to set current question');

            const question = await res.json();
            appendSystemNotice(noticeText);
            appendQuestion(question);
            scrollToBottom();
            answerInput.focus();
        } catch (error) {
            console.error(error);
            appendSystemNotice('질문 전환에 실패했습니다. 잠시 후 다시 시도해주세요.');
        } finally {
            setLoading(false);
        }
    }

    async function syncCurrentQuestionIfSessionActive() {
        if (!currentSessionId) return;

        try {
            const res = await fetch(`/api/interviews/${currentSessionId}/current-question`);
            if (!res.ok) {
                if (res.status === 400 || res.status === 404 || res.status === 409) {
                    endSessionLocally('Session Ended');
                }
                return;
            }

            const latestQuestion = await res.json();
            if (!latestQuestion || !latestQuestion.questionId) return;

            if (currentQuestionId !== latestQuestion.questionId) {
                appendSystemNotice('질문 관리에서 변경된 내용이 반영되어 현재 질문을 갱신했습니다.');
                appendQuestion(latestQuestion);
                scrollToBottom();
            }
        } catch (error) {
            console.error(error);
        }
    }

    function appendQuestion(question) {
        currentQuestionId = question.questionId;
        askedQuestionIds.add(question.questionId);
        applyQuestionFilters();

        const div = document.createElement('div');
        div.className = 'message interviewer';
        
        div.innerHTML = `
            <div class="message-content">
                <div class="message-meta">
                    <span class="topic-tag">${escapeHTML(question.topic)}</span>
                    <span class="diff-tag">Lv ${question.difficultyLevel}</span>
                </div>
                <div class="text">${formatText(question.content)}</div>
            </div>
        `;
        chatHistory.appendChild(div);
        autoRevealBestAnswer(question.questionId);
    }

    async function autoRevealBestAnswer(questionId) {
        if (!currentSessionId || !questionId) return;

        try {
            const res = await fetch(`/api/interviews/${currentSessionId}/best-answer`, {
                method: 'GET'
            });
            if (!res.ok) return;

            const data = await res.json();
            if (currentQuestionId !== questionId) return;
            appendBestAnswer(data.bestAnswer, data.topic);
            scrollToBottom();
        } catch (error) {
            console.error(error);
        }
    }

    function appendAnswer(text) {
        const div = document.createElement('div');
        div.className = 'message candidate';
        div.innerHTML = `
            <div class="message-content">
                <div class="text">${formatText(text)}</div>
            </div>
        `;
        chatHistory.appendChild(div);
        scrollToBottom();
    }

    function appendFeedback(feedbackText, passed) {
        // Find the last candidate message and append feedback
        const candidateMessages = chatHistory.querySelectorAll('.message.candidate .message-content');
        if (candidateMessages.length === 0) return;
        
        const lastMsg = candidateMessages[candidateMessages.length - 1];
        
        const feedbackDiv = document.createElement('div');
        feedbackDiv.className = `feedback-box ${passed ? 'passed' : 'failed'}`;
        feedbackDiv.innerHTML = `<strong>Feedback:</strong> ${formatText(feedbackText)}`;
        
        lastMsg.appendChild(feedbackDiv);
    }

    function appendSystemNotice(text) {
        const div = document.createElement('div');
        div.className = 'system-notice';
        div.textContent = text;
        chatHistory.appendChild(div);
    }

    function appendAnswerGuide(guideText, topic) {
        const div = document.createElement('div');
        div.className = 'message interviewer answer-guide';
        div.innerHTML = `
            <div class="message-content">
                <div class="message-meta">
                    <span class="topic-tag">${escapeHTML(topic || 'Guide')}</span>
                    <span class="diff-tag">Answer Guide</span>
                </div>
                <div class="text">
                    <strong>[답변 가이드]</strong><br>
                    ${formatText(guideText)}
                </div>
            </div>
        `;
        chatHistory.appendChild(div);
    }

    function appendBestAnswer(bestAnswerText, topic) {
        const div = document.createElement('div');
        div.className = 'message candidate best-answer-message';
        const editable = isSelfIntroTopic(topic || '') && currentQuestionId != null;
        if (editable) {
            div.classList.add('editable-best-answer');
        }
        if (editable) {
            div.innerHTML = `
                <div class="message-content">
                    <div class="message-meta">
                        <span class="topic-tag">${escapeHTML(topic || 'Best Answer')}</span>
                        <span class="diff-tag">Best Answer</span>
                    </div>
                    <div class="text"><strong>[Best 답변]</strong></div>
                    <div class="best-answer-preview-wrap">
                        <div class="text best-answer-preview"></div>
                    </div>
                    <div class="best-answer-editor hidden">
                        <textarea
                            class="best-answer-editor-input"
                            data-best-answer-editor="${currentQuestionId}"
                            rows="7"
                            placeholder="이 질문의 Best 답변을 작성/수정하고 저장할 수 있습니다."
                        ></textarea>
                    </div>
                    <div class="best-answer-editor-actions">
                        <button
                            class="text-btn"
                            type="button"
                            data-action="toggle-best-answer-edit"
                        >
                            답변 수정
                        </button>
                        <button
                            class="text-btn"
                            type="button"
                            data-action="save-best-answer-chat"
                            data-question-id="${currentQuestionId}"
                            disabled
                        >
                            답변 저장
                        </button>
                    </div>
                </div>
            `;
        } else {
            div.innerHTML = `
                <div class="message-content">
                    <div class="message-meta">
                        <span class="topic-tag">${escapeHTML(topic || 'Best Answer')}</span>
                        <span class="diff-tag">Best Answer</span>
                    </div>
                    <div class="text">
                        <strong>[Best 답변]</strong><br>
                        ${formatText(bestAnswerText)}
                    </div>
                </div>
            `;
        }
        chatHistory.appendChild(div);
        if (editable) {
            const editor = div.querySelector(`textarea[data-best-answer-editor="${currentQuestionId}"]`);
            const preview = div.querySelector('.best-answer-preview');
            if (editor) {
                editor.value = bestAnswerText || '';
            }
            if (preview) {
                preview.innerHTML = formatText(bestAnswerText || '');
            }
            div.dataset.editing = 'false';
        }
    }

    function endSessionLocally(reason = "Session Ended") {
        currentSessionId = null;
        currentQuestionId = null;
        askedQuestionIds = new Set();
        chatSubtitle.textContent = reason;
        chatInputContainer.classList.add('hidden');
        setupSection.classList.remove('hidden');
        sessionInfo.classList.add('hidden');
        applyQuestionFilters();
    }

    function setLoading(isLoading) {
        if (isLoading) {
            loadingOverlay.classList.remove('hidden');
        } else {
            loadingOverlay.classList.add('hidden');
        }
    }

    function scrollToBottom() {
        chatHistory.scrollTop = chatHistory.scrollHeight;
    }

    function formatText(text) {
        if (!text) return '';
        return escapeHTML(text).replace(/\n/g, '<br>');
    }

    function escapeHTML(str) {
        return str.replace(/[&<>'"]/g, 
            tag => ({
                '&': '&amp;',
                '<': '&lt;',
                '>': '&gt;',
                "'": '&#39;',
                '"': '&quot;'
            }[tag])
        );
    }
});
