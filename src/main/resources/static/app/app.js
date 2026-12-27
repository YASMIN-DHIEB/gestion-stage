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
    stages: { title: 'Stages', noDelete: true, fields: [
        ['sujet', 'Sujet', 'text', true], ['description', 'Description'],
        ['dateDebut', 'Début', 'date', true], ['dateFin', 'Fin', 'date', true],
        ['statut', 'Statut', 'select', true, 'statuts'],
        ['etudiantId', 'Étudiant', 'select', true, 'etudiants'],
        ['enseignantId', 'Encadrant', 'select', true, 'enseignants'],
        ['entrepriseId', 'Entreprise', 'select', true, 'entreprises']] },
    statistiques: { title: 'Statistiques', fields: [] }
};
const $ = id => document.getElementById(id);
let current = 'etudiants';
let editingId = null;
let options = {};
let filter = '';
// textContent (never innerHTML) protects against script injection
function el(tag, text = '', props = {}) {
    const node = Object.assign(document.createElement(tag), props);
    node.textContent = text;
    return node;
}
async function run(action) {
    $('message').textContent = '';
    try { await action(); }
    catch (error) { $('message').textContent = error.message; }
}
async function loadOptions() {
14
    const [etudiants, enseignants, entreprises] = await Promise.all(
        ['etudiants', 'enseignants', 'entreprises'].map(p => api(p)));
    options = {
        statuts: STATUTS.map(s => [s, s]),
        etudiants: etudiants.map(e => [e.id, fullName(e)]),
        enseignants: enseignants.map(e => [e.id, fullName(e)]),
        entreprises: entreprises.map(e => [e.id, e.raisonSociale])
    };
}
function select(name, list, emptyLabel) {
    const node = el('select', '', { name });
    node.append(el('option', emptyLabel, { value: '' }));
    list.forEach(([value, label]) => node.append(el('option', label, { value })));
    return node;
}
function buildForm(page, item = {}) {
    const form = $('form');
    form.replaceChildren();
    editingId = item.id ?? null;
    for (const [name, label, type = 'text', required = false, source] of page.fields) {
        const input = type === 'select'
            ? select(name, options[source], '-- choisir --')
            : el('input', '', { name, type });
        input.required = required;
        input.value = item[name] ?? '';
        const wrapper = el('label', label);
        wrapper.append(input);
        form.append(wrapper);
    }
    if (!page.fields.length) return;
    form.append(el('button', editingId ? 'Modifier' : 'Ajouter', { type: 'submit' }));
    if (editingId) {
        const cancel = el('button', 'Annuler', { type: 'button' });
        cancel.onclick = () => buildForm(page);
        form.append(cancel);
    }
}
// Lets a student or a teacher see only their own internships (no login yet)
function buildFilters() {
    const box = $('filters');
    box.replaceChildren();
    if (current !== 'stages') return;
    for (const [param, source, text] of [['etudiantId', 'etudiants', 'Tous les étudiants'],
                                         ['enseignantId', 'enseignants', 'Tous les encadrants']]) {
        const node = select(param, options[source], text);
        if (filter.startsWith(param + '=')) node.value = filter.split('=')[1];
        node.onchange = () => {
            filter = node.value ? `${param}=${node.value}` : '';
            run(render);
        };
        box.append(node);
    }
}
function row(cells, tag = 'td') {
    const tr = el('tr');
    cells.forEach(c => tr.append(el(tag, c ?? '')));
    return tr;
}
async function render() {
    const page = PAGES[current];
    $('title').textContent = page.title;
    const table = $('table');
    table.replaceChildren();
    if (current === 'statistiques') {
        buildFilters();
        buildForm(page);
        const s = await api('stages/statistiques');
        table.append(row(['Indicateur', 'Nombre'], 'th'), row(['Total', s.total]),
            row(['Sans encadrant', s.sansEnseignant]),
            ...Object.entries(s.parStatut).map(entry => row(entry)));
        return;
    }
    await loadOptions();
    buildFilters();
    buildForm(page);
    const items = await api(current === 'stages' && filter ? `stages?${filter}` : current);
    table.append(row([...page.fields.map(f => f[1]), 'Actions'], 'th'));
15
    for (const item of items) {
        const tr = row(page.fields.map(([name]) =>
            name.endsWith('Id') ? item[name.replace('Id', 'Nom')] : item[name]));
        const actions = el('td');
        const edit = el('button', 'Éditer', { type: 'button' });
        edit.onclick = () => buildForm(page, item);
        actions.append(edit);
        if (!page.noDelete) {
            const remove = el('button', 'Supprimer', { type: 'button' });
            remove.onclick = () => run(async () => {
                if (!confirm('Confirmer la suppression ?')) return;
                await api(`${current}/${item.id}`, 'DELETE');
                await render();
            });
            actions.append(remove);
        }
        tr.append(actions);
        table.append(tr);
    }
}
$('form').addEventListener('submit', event => {
    event.preventDefault();
    run(async () => {
        const body = Object.fromEntries([...new FormData($('form'))]
            .map(([key, value]) => [key, value.trim() || null]));
        await api(editingId ? `${current}/${editingId}` : current,
            editingId ? 'PUT' : 'POST', body);
        await render();
    });
});
for (const [key, page] of Object.entries(PAGES)) {
    const button = el('button', page.title, { type: 'button' });
    button.onclick = () => { current = key; filter = ''; run(render); };
    $('tabs').append(button);
}
run(render);
