const $ = selector => document.querySelector(selector);
const form = $('form'), dialog = $('dialog');
let editing, key, protectedWrites;
const sources = [
  ['Our products','73997','/api/products'],
  ['External products','Studio Supply','/api/partners/peer/products']

];
function el(tag, text = '') {
  const node = document.createElement(tag);
  node.textContent = text;
  return node;
}
function action(text, fn) {
  const button = el('button', text);
  button.onclick = fn;
  return button;
}
function edit(item) {
  editing = item;
  form.reset();
  $('form h2').textContent = item ? 'Edit product' : 'New product';
  $('form p').textContent = '';
  for (const field of form.elements) if (item && field.name) field.value = item[field.name] ?? '';
  dialog.showModal();
}
async function write(method, item, data) {
  if (protectedWrites === undefined) protectedWrites = (await (await fetch('/api/info')).json()).protectedWrites;
  if (protectedWrites && !key) key = prompt('Enter the editor key for this session');
  if (protectedWrites && !key) throw Error('An editor key is required.');
  const headers = {'Content-Type':'application/json'};
  if (key) headers.Authorization = 'Bearer ' + key;
  const response = await fetch('/api/products' + (item ? '/' + item.id : ''),
    {method, headers, body:JSON.stringify(data)});
  if (response.status === 401) { key = null; throw Error('Check your editor key.'); }
  if (!response.ok) throw Error(response.status === 404 ? 'Record removed. Refresh the catalogue.' : 'Could not save. Check the fields and retry.');
  await panels[0].load();
}
async function remove(item) {
  if (confirm('Delete ' + item.name + ' from your inventory?')) {
    try { await write('DELETE',item); } catch (error) { alert(error.message); }
  }
}
form.onsubmit = async event => {
  event.preventDefault();
  const data = Object.fromEntries(new FormData(form));
  data.price = Number(data.price);
  data.stock = Number(data.stock);
  event.submitter.disabled = true;
  try { await write(editing ? 'PUT' : 'POST', editing, data); dialog.close(); }
  catch (error) { $('form p').textContent = error.message; }
  finally { event.submitter.disabled = false; }
};
function panel([title, id, url], index) {
  const section = el('section'), heading = el('div'), status = el('small'), list = el('div');
  heading.className = 'heading';
  heading.append(el('h2', title), el('span',id), status);
  section.append(heading,list);
  $('#catalogues').append(section);
  let rows, version = 0;
  function show() {
    if (!rows) return;
    list.replaceChildren();
    const term = $('#search').value.trim().toLowerCase();
    const visible = rows.filter(p => (p.name + ' ' + (p.category || '')).toLowerCase().includes(term));
    status.textContent = (index ? 'Read only' : 'Local') + ' · ' + visible.length + ' items';
    if (!visible.length) list.append(el('p',term ? 'No matching products.' : 'No products yet.'));
    for (const p of visible) {
      const row = el('article'), details = el('div'), stock = el('small', p.stock ? p.stock + ' in stock' : 'Sold out');
      details.append(el('b',p.name), el('small',p.description));
      if (!p.stock) stock.className = 'out';
      row.append(details, el('small',p.category || 'General'), stock, el('b',Number(p.price).toFixed(2)+' '+p.currency));
      if (!index) {
        const controls = el('div');
        controls.append(action('Edit',()=>edit(p)),action('Delete',()=>remove(p)));
        row.append(controls);
      }
      list.append(row);
    }
  }
  async function load() {
    const current = ++version;
    status.textContent = index ? 'Connecting… Allow up to 55 seconds' : 'Loading…';
    try {
      const result = await fetch(url);
      if (!result.ok) throw Error();
      const data = await result.json();
      if (current !== version) return;
      rows = data;
      show();
    } catch {
      if (current !== version) return;
      rows = null;
      status.textContent = 'Unavailable';
      list.replaceChildren(el('p',index ? 'Supplier offline. You can still manage your own products.' : 'Local inventory unavailable.'), action('Retry',load));
    }
  }
  return {load,show};
}
const panels = sources.map(panel);
$('#cancel').onclick = () => dialog.close();
$('#add').onclick = () => edit();
$('#search').oninput = () => panels.forEach(p => p.show());
$('#refresh').onclick = () => panels.forEach(p => p.load());
$('#refresh').click();
fetch('/api/info').then(r=>r.json()).then(info=>{document.querySelector('#peer').href=info.partners.peer});
