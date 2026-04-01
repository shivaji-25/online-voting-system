document.addEventListener('DOMContentLoaded', async () => {
    if (typeof api === 'undefined' || !isAuthenticated()) {
        window.location.href = 'index.html';
        return;
    }

    const container = document.getElementById('pollsContainer');
    if (!container) return;

    try {
        const polls = await api.polls.list();
        if (polls.length === 0) {
            container.innerHTML = '<div class="glass-panel p-8 text-center text-white/40">No active polls at the moment.</div>';
            return;
        }

        container.innerHTML = polls.map(poll => `
            <div class="glass-panel p-10 poll-card border-white/60 hover:-translate-y-2 transition-all duration-300" data-poll-id="${poll.id}">
                <div class="flex items-center justify-between mb-8">
                    <div class="flex items-center space-x-4">
                        <span class="badge ${poll.status === 'ACTIVE' ? 'bg-blue-50 text-blue-600 border border-blue-100' : 'bg-slate-100 text-slate-500'}">${poll.status}</span>
                        <span class="text-[10px] text-slate-400 font-orbitron font-bold uppercase tracking-[0.3em] bg-slate-50 px-3 py-1 rounded-lg">${poll.code}</span>
                    </div>
                    <div class="text-[10px] text-slate-400 font-bold uppercase tracking-widest flex items-center bg-white/50 px-3 py-1.5 rounded-lg border border-white/60">
                        <i data-lucide="clock" class="w-3.5 h-3.5 mr-2 text-blue-500"></i>
                        <span>Live on Ledger</span>
                    </div>
                </div>
                <h4 class="text-3xl font-orbitron font-bold mb-4 text-slate-900 text-gradient">${escapeHtml(poll.title)}</h4>
                <p class="text-sm text-slate-500 mb-10 font-bold leading-relaxed">${escapeHtml(poll.description || '')}</p>
                <div class="poll-options grid grid-cols-1 gap-4" data-poll-id="${poll.id}"></div>
                <div class="mt-10 pt-8 border-t border-slate-100 flex items-center justify-between">
                    <div class="flex items-center space-x-3 text-slate-400 font-bold text-[10px] uppercase tracking-[0.2em]" id="voteStatus-${poll.id}">
                        <i data-lucide="shield-off" class="w-4 h-4"></i>
                        <span>No Ballot Registered</span>
                    </div>
                    <div class="flex items-center space-x-2">
                        <div class="w-2 h-2 rounded-full bg-blue-500 shadow-[0_0_10px_rgba(59,130,246,0.5)]"></div>
                        <span class="text-[9px] font-black text-slate-500 uppercase tracking-widest">Protocol v2.1</span>
                    </div>
                </div>
            </div>
        `).join('');

        for (const poll of polls) {
            const optsEl = container.querySelector(`.poll-options[data-poll-id="${poll.id}"]`);
            const card = container.querySelector(`.poll-card[data-poll-id="${poll.id}"]`);
            if (!optsEl || !card) continue;

            if (poll.status !== 'ACTIVE') {
                optsEl.innerHTML = '<div class="py-10 text-center bg-slate-50/50 rounded-2xl border border-dashed border-slate-200"><p class="text-slate-400 text-[10px] font-black uppercase tracking-[0.4em]">Governance cycle complete</p></div>';
                continue;
            }

            optsEl.innerHTML = poll.options.map(opt => {
                let candidateInfo = '';
                if (opt.candidate) {
                    candidateInfo = `
                        <div class="flex items-center space-x-3 mb-3 group-hover:translate-x-1 transition-transform">
                            <div class="text-left">
                                <p class="text-[11px] font-black text-slate-900 uppercase tracking-tight">${escapeHtml(opt.candidate.name)}</p>
                                <p class="text-[9px] text-slate-400 uppercase tracking-[0.2em] font-black">${escapeHtml(opt.candidate.partyName)}</p>
                            </div>
                        </div>
                    `;
                }
                return `
                    <button type="button" class="vote-option w-full group relative p-6 bg-white/40 border border-white/80 rounded-2xl hover:bg-slate-900 hover:border-slate-900 hover:shadow-2xl hover:shadow-slate-900/20 active:scale-[0.98] transition-all duration-500"
                        data-poll-id="${poll.id}" data-option-id="${opt.id}">
                        <div class="flex items-center justify-between">
                            <div class="flex-1">
                                ${candidateInfo}
                                <span class="text-[11px] font-black text-slate-400 uppercase tracking-[0.3em] group-hover:text-white transition-colors block mt-2 text-left px-1">${escapeHtml(opt.label)}</span>
                            </div>
                            <div class="w-10 h-10 rounded-2xl border-2 border-slate-200 group-hover:border-white/30 group-hover:bg-white/10 flex items-center justify-center transition-all duration-500">
                                <div class="w-2.5 h-2.5 rounded-full bg-blue-600 opacity-0 group-hover:opacity-100 scale-0 group-hover:scale-100 transition-all duration-500 shadow-[0_0_15px_rgba(37,99,235,0.8)]"></div>
                            </div>
                        </div>
                    </button>
                `;
            }).join('');

            optsEl.querySelectorAll('.vote-option').forEach(btn => {
                btn.addEventListener('click', async () => {
                    const originalHtml = btn.innerHTML;
                    try {
                        btn.disabled = true;
                        btn.innerHTML = '<div class="flex items-center justify-center py-2"><span class="animate-pulse font-orbitron text-[10px] tracking-widest">RECORDING...</span></div>';
                        await api.votes.cast(poll.id, parseInt(btn.dataset.optionId));
                        card.querySelector(`#voteStatus-${poll.id}`).innerHTML = `
                            <div class="flex items-center space-x-2 text-green-500">
                                <i data-lucide="check-circle" class="w-4 h-4"></i>
                                <span class="text-[10px] font-black uppercase tracking-widest">Ballot Registered</span>
                            </div>
                        `;
                        optsEl.querySelectorAll('.vote-option').forEach(b => b.remove());
                        if (typeof lucide !== 'undefined') lucide.createIcons();
                    } catch (err) {
                        alert(err.message || 'Vote failed');
                        btn.disabled = false;
                        btn.innerHTML = originalHtml;
                        if (typeof lucide !== 'undefined') lucide.createIcons();
                    }
                });
            });
        }

        if (typeof lucide !== 'undefined') lucide.createIcons();
    } catch (err) {
        container.innerHTML = `<div class="glass-panel p-8 text-center text-red-400">${escapeHtml(err.message)}</div>`;
    }
});

function escapeHtml(s) {
    if (!s) return '';
    const div = document.createElement('div');
    div.textContent = s;
    return div.innerHTML;
}
