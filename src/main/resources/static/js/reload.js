console.log('reload.js')
const evtSource = new EventSource("/reload");
evtSource.onmessage = function (event) {
    console.log('received', event)
    window.location.reload()
}
