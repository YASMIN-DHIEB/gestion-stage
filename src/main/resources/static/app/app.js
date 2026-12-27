import { api } from './api.js';

const STATUTS = ['EN_ATTENTE', 'EN_COURS', 'TERMINE', 'ANNULE'];
const fullName = p => `${p.nom} ${p.prenom}`;

// Field: [name, label, type, required, source of options]
const PAGES = {
    etudiants: { title: 'Étudiants', fields: [
        ['matricule', 'Matricule', 'text', true], ['nom', 'Nom', 'text', true],
        ['prenom', 'Prénom', 'text', true], ['email', 'Email', 'email', true],
        ['telephone', 'Téléphone'], ['filiere', 'Filière'], ['niveau', 'Niveau']] },
    enseignants: { title: 'Enseignants', fields: [
        ['nom', 'Nom', 'text', true], ['prenom', 'Prénom', 'text', true],
        ['email', 'Email', 'email', true], ['telephone', 'Téléphone'],
        ['specialite', 'Spécialité']] },
    entreprises: { title: 'Entreprises', fields: [
        ['raisonSociale', 'Raison sociale', 'text', true], ['adresse', 'Adresse'],
        ['secteurActivite', 'Secteur'], ['email', 'Email', 'email'],
        ['telephone', 'Téléphone'], ['siteWeb', 'Site web']] },
    stages: { title: 'Stages', fields: [
        ['sujet', 'Sujet', 'text', true], ['description', 'Description'],
        ['dateDebut', 'Début', 'date', true], ['dateFin', 'Fin', 'date', true],
        ['statut', 'Statut', 'select', true, 'statuts'],
        ['etudiantId', 'Étudiant', 'select', true, 'etudiants'],
        ['enseignantId', 'Encadrant', 'select', true, 'enseignants'],
        ['entrepriseId', 'Entreprise', 'select', true, 'entreprises']] },
    statistiques: { title: 'Vue d’ensemble', fields: [] }
};

const LABELS = { EN_ATTENTE: 'En attente', EN_COURS: 'En cours', TERMINE: 'Terminé', ANNULE: 'Annulé' };
const COLORS = { EN_ATTENTE: '#a9aecb', EN_COURS: '#c6f432', TERMINE: '#4338ff', ANNULE: '#e5484d' };
const ONE = { etudiants: 'un étudiant', enseignants: 'un enseignant', entreprises: 'une entreprise', stages: 'un stage' };
const $ = id => document.getElementById(id);
let current = 'statistiques', editingId = null, items = [], options = {}, filter = '';

// Text is always added as text nodes, never as HTML
function el(tag, props = {}, ...children) {
    const node = Object.assign(document.createElement(tag), props);
    node.append(...children.filter(c => c !== null && c !== undefined));
    return node;
}
function toast(text) {
    $('toast').textContent = text;
    $('toast').classList.add('show');
    setTimeout(() => $('toast').classList.remove('show'), 3000);
}
async function loadOptions() {
    const [e, t, c] = await Promise.all(['etudiants', 'enseignants', 'entreprises'].map(p => api(p)));
    options = {
        statuts: STATUTS.map(s => [s, LABELS[s]]),
        etudiants: e.map(x => [x.id, fullName(x)]),
        enseignants: t.map(x => [x.id, fullName(x)]),
        entreprises: c.map(x => [x.id, x.raisonSociale])
    };
}
function select(name, list, empty) {
    return el('select', { name, ariaLabel: empty }, el('option', { value: '' }, empty),
        ...list.map(([value, label]) => el('option', { value }, label)));
}
function openForm(item = {}) {
    editingId = item.id ?? null;
    const fields = PAGES[current].fields.map(([name, label, type = 'text', required = false, source]) => {
        const input = type === 'select' ? select(name, options[source], 'Choisir')
            : el(name === 'description' ? 'textarea' : 'input', { name });
        if (input.tagName === 'INPUT') input.type = type;
        input.required = required;
        input.value = item[name] ?? '';
        return el('label', {}, label, input);
    });
    $('form').replaceChildren(
        el('h2', {}, editingId ? 'Modifier' : 'Ajouter ' + ONE[current]), ...fields,
        el('p', { className: 'error', id: 'error', role: 'alert' }),
        el('button', { className: 'primary' }, 'Enregistrer'),
        el('button', { type: 'button', onclick: () => $('drawer').close() }, 'Annuler'));
    $('drawer').showModal();
}
function actions(item) {
    const remove = async () => {
        if (!confirm('Supprimer définitivement ?')) return;
        try {
            await api(`${current}/${item.id}`, 'DELETE');
            toast('Supprimé');
            await render();
        } catch (error) { toast(error.message); }
    };
    return el('div', { className: 'actions' },
        el('button', { type: 'button', onclick: () => openForm(item) }, 'Modifier'),
        el('button', { type: 'button', className: 'danger', onclick: remove }, 'Supprimer'));
}
function stageCard(s) {
    const start = new Date(s.dateDebut), end = new Date(s.dateFin);
    const done = Math.round(Math.min(1, Math.max(0, (Date.now() - start) / (end - start))) * 100);
    const bar = el('i');
    bar.style.width = done + '%';
    return el('article', { className: 'card' },
        el('span', { className: 'pill ' + s.statut }, LABELS[s.statut]),
        el('h2', {}, s.sujet),
        el('div', {}, `${s.etudiantNom} chez ${s.entrepriseNom}`,
            el('br'), el('small', {}, 'Encadrant : ' + (s.enseignantNom ?? 'à affecter'))),
        el('div', { className: 'route', title: `${done} % de la période écoulée` }, bar),
        el('small', { className: 'dates' }, el('span', {}, start.toLocaleDateString('fr-FR')),
            el('span', {}, end.toLocaleDateString('fr-FR'))),
        actions(s));
}
function personRow(x) {
    const name = x.raisonSociale ?? fullName(x);
    const details = [x.matricule, x.email, x.filiere, x.specialite, x.secteurActivite, x.telephone];
    return el('div', { className: 'row' },
        el('span', { className: 'avatar' }, name.slice(0, 2).toUpperCase()),
        el('div', { className: 'who' }, el('b', {}, name),
            el('small', {}, details.filter(Boolean).join(', '))),
        actions(x));
}
function draw() {
    const query = $('search').value.toLowerCase();
    const found = items.filter(x => Object.values(x).join(' ').toLowerCase().includes(query));
    const stages = current === 'stages';
    $('view').className = !found.length ? '' : stages ? 'grid' : 'list';
    $('view').replaceChildren(...(found.length ? found.map(stages ? stageCard : personRow)
        : [el('p', {}, query ? 'Aucun résultat. Essayez un autre mot.' : 'Rien ici pour le moment. Ajoutez le premier élément.')]));
}
function drawStats(s) {
    let angle = 0;
    const slices = STATUTS.map(k => {
        const from = angle;
        angle += s.total ? (s.parStatut[k] ?? 0) / s.total * 360 : 0;
        return `${COLORS[k]} ${from}deg ${angle}deg`;
    });
    const donut = el('div', { className: 'donut' }, el('div', {},
        el('span', { className: 'big' }, s.total), el('small', {}, 'stages au total')));
    donut.style.background = `conic-gradient(${slices.join(',')}, var(--line) 0)`;
    $('view').className = 'stats';
    $('view').replaceChildren(donut, el('div', { className: 'legend' },
        ...STATUTS.map(k => el('p', {}, el('span', { className: 'pill ' + k }, LABELS[k]),
            el('b', {}, s.parStatut[k] ?? 0))),
        el('p', {}, 'Sans encadrant', el('b', {}, s.sansEnseignant))));
}
async function render() {
    const page = current, stats = page === 'statistiques';
    $('title').textContent = PAGES[page].title;
    $('tools').hidden = stats;
    $('add').textContent = 'Ajouter ' + (ONE[page] ?? '');
    for (const b of $('tabs').children) b.ariaCurrent = b.value === page ? 'page' : 'false';
    $('view').replaceChildren(el('p', {}, 'Chargement…'));
    try {
        if (stats) return drawStats(await api('stages/statistiques'));
        await loadOptions();
        const data = await api(page === 'stages' && filter ? `stages?${filter}` : page);
        if (page !== current) return;
        items = data;
        $('filters').replaceChildren(...(page !== 'stages' ? [] :
            [['etudiantId', 'etudiants', 'Tous les étudiants'], ['enseignantId', 'enseignants', 'Tous les encadrants']]
            .map(([param, source, label]) => {
                const node = select(param, options[source], label);
                if (filter.startsWith(param + '=')) node.value = filter.split('=')[1];
                node.onchange = () => { filter = node.value ? `${param}=${node.value}` : ''; render(); };
                return node;
            })));
        draw();
    } catch (error) {
        $('view').className = '';
        $('view').replaceChildren(el('p', { className: 'error' }, error.message));
    }
}
$('form').onsubmit = async event => {
    event.preventDefault();
    const body = Object.fromEntries([...new FormData($('form'))].map(([k, v]) => [k, v.trim() || null]));
    try {
        await api(editingId ? `${current}/${editingId}` : current, editingId ? 'PUT' : 'POST', body);
        $('drawer').close();
        toast('Enregistré');
        await render();
    } catch (error) { $('error').textContent = error.message; }
};
$('add').onclick = () => openForm();
$('search').oninput = draw;
$('theme').onclick = () => {
    const root = document.documentElement;
    root.dataset.theme = root.dataset.theme === 'dark' ? 'light' : 'dark';
};
for (const key of ['statistiques', 'stages', 'etudiants', 'enseignants', 'entreprises']) {
    $('tabs').append(el('button', { type: 'button', value: key, onclick: () => {
        current = key; filter = ''; $('search').value = ''; render();
    } }, PAGES[key].title));
}
render();
