var __awaiter = (this && this.__awaiter) || function (thisArg, _arguments, P, generator) {
    function adopt(value) { return value instanceof P ? value : new P(function (resolve) { resolve(value); }); }
    return new (P || (P = Promise))(function (resolve, reject) {
        function fulfilled(value) { try { step(generator.next(value)); } catch (e) { reject(e); } }
        function rejected(value) { try { step(generator["throw"](value)); } catch (e) { reject(e); } }
        function step(result) { result.done ? resolve(result.value) : adopt(result.value).then(fulfilled, rejected); }
        step((generator = generator.apply(thisArg, _arguments || [])).next());
    });
};
var nova;
(function (nova) {
    var remote;
    (function (remote) {
        class Instruction {
        }
        class PathCommand {
            constructor(pathAndQuery, content) {
                this.pathAndQuery = pathAndQuery;
                if (content != null) {
                    this.content = JSON.stringify(content);
                }
            }
        }
        function openServerSideConnection(url) {
            const eventSource = new EventSource(url).onmessage = (event) => {
                let text = event.data;
                let instructions = JSON.parse(text);
                run(instructions);
            };
            return eventSource;
        }
        remote.openServerSideConnection = openServerSideConnection;
        function postWebSocket(webSocket, pathAndQuery, content = null, error = null) {
            return __awaiter(this, void 0, void 0, function* () {
                webSocket.send(JSON.stringify(new PathCommand(pathAndQuery, content)));
            });
        }
        remote.postWebSocket = postWebSocket;
        function bindToRemote(webSocket) {
            return __awaiter(this, void 0, void 0, function* () {
                webSocket.onmessage = (ev) => {
                    let text = ev.data;
                    let instructions = JSON.parse(text);
                    console.log(instructions);
                    run(instructions);
                };
            });
        }
        remote.bindToRemote = bindToRemote;
        function onCheckboxChange(evt, pathAndQuery) {
            return __awaiter(this, void 0, void 0, function* () {
                var checkbox = evt.target;
                return yield nova.remote.postStatic(pathAndQuery + "&checked=" + checkbox.checked);
            });
        }
        remote.onCheckboxChange = onCheckboxChange;
        function getRemote(id, pathAndQuery) {
            return __awaiter(this, void 0, void 0, function* () {
                return yield fetch(pathAndQuery, {
                    method: "GET",
                    headers: { 'Content-Type': 'text/html' },
                }).then(response => {
                    if (response.ok) {
                        return response.text();
                    }
                })
                    .then((text) => {
                    if (text != undefined) {
                        document.getElementById(id).innerHTML = text;
                    }
                });
            });
        }
        remote.getRemote = getRemote;
        function getStatic(pathAndQuery, error = null) {
            return __awaiter(this, void 0, void 0, function* () {
                return yield fetch(pathAndQuery, {
                    method: "GET",
                    headers: { 'Content-Type': 'application/json' },
                }).then(response => {
                    if (response.ok) {
                        return response.json();
                    }
                    else if (error != null) {
                        error();
                    }
                })
                    .then((instructions) => {
                    run(instructions);
                });
            });
        }
        remote.getStatic = getStatic;
        function postStaticInterval(interval, pathAndQuery, data = null, error = null) {
            return __awaiter(this, void 0, void 0, function* () {
                setInterval(() => { postStatic(pathAndQuery, data, error); }, interval);
            });
        }
        remote.postStaticInterval = postStaticInterval;
        function getStaticInterval(interval, pathAndQuery, error = null) {
            return __awaiter(this, void 0, void 0, function* () {
                setInterval(() => { getStatic(pathAndQuery, error); }, interval);
            });
        }
        remote.getStaticInterval = getStaticInterval;
        function postStaticTimeout(timeout, pathAndQuery, data = null, error = null) {
            return __awaiter(this, void 0, void 0, function* () {
                setTimeout(() => { postStatic(pathAndQuery, data, error); }, timeout);
            });
        }
        remote.postStaticTimeout = postStaticTimeout;
        function getStaticTimeout(timeout, pathAndQuery, error = null) {
            return __awaiter(this, void 0, void 0, function* () {
                setInterval(() => { getStatic(pathAndQuery, error); }, timeout);
            });
        }
        remote.getStaticTimeout = getStaticTimeout;
        function postStatic(pathAndQuery, data = null, error = null) {
            return __awaiter(this, void 0, void 0, function* () {
                return yield fetch(pathAndQuery, {
                    method: "POST",
                    headers: { 'Content-Type': 'application/json' },
                    body: data
                }).then(response => {
                    if (response.ok) {
                        return response.json();
                    }
                    else if (error != null) {
                        if (error != null) {
                            error(response);
                        }
                    }
                })
                    .then((instructions) => {
                    run(instructions);
                });
            });
        }
        remote.postStatic = postStatic;
        function postForNative(pathAndQuery, data) {
            var returnResult;
            var returnSuccess = false;
            $.ajax({ url: pathAndQuery,
                type: "POST",
                contentType: "application/json",
                async: false,
                dataType: "json",
                cache: false,
                data: data,
                success: function (result, status, xhr) {
                    returnResult = result;
                    returnSuccess = true;
                },
                error: function (xhr) {
                } });
            return JSON.stringify({ success: returnSuccess, result: returnResult });
        }
        remote.postForNative = postForNative;
        function postUrlEncoded(action, obj) {
            return __awaiter(this, void 0, void 0, function* () {
                let params = new URLSearchParams();
                for (const key in obj) {
                    params.append(key, obj[key]);
                }
                return yield fetch(action, {
                    method: "POST",
                    body: params
                }).then(response => {
                    if (response.ok) {
                        return response.json();
                    }
                })
                    .then((instructions) => {
                    run(instructions);
                });
            });
        }
        remote.postUrlEncoded = postUrlEncoded;
        function preventDefault(event) {
            return __awaiter(this, void 0, void 0, function* () {
                event.preventDefault();
            });
        }
        remote.preventDefault = preventDefault;
        function submit(event, formId = null) {
            return __awaiter(this, void 0, void 0, function* () {
                event.preventDefault();
                let formEvent = event;
                let form = (formId == null ? event.currentTarget : document.getElementById(formId));
                let formData = new FormData(form);
                let params = new URLSearchParams();
                for (const pair of formData) {
                    params.append(pair[0], pair[1].toString());
                }
                return yield fetch(form.action, {
                    method: "POST",
                    body: params
                }).then(response => {
                    if (response.ok) {
                        return response.json();
                    }
                })
                    .then((instructions) => {
                    run(instructions);
                });
            });
        }
        remote.submit = submit;
        function postFormUrlEncoded(id, action = null) {
            return __awaiter(this, void 0, void 0, function* () {
                let form = document.getElementById(id);
                let data = new FormData(form);
                let params = new URLSearchParams();
                for (const pair of data) {
                    params.append(pair[0], pair[1].toString());
                }
                return yield fetch(action != null ? action : form.action, {
                    method: "POST",
                    body: params
                }).then(response => {
                    if (response.ok) {
                        return response.json();
                    }
                })
                    .then((instructions) => {
                    run(instructions);
                });
            });
        }
        remote.postFormUrlEncoded = postFormUrlEncoded;
        function postForm(id, action = null) {
            return __awaiter(this, void 0, void 0, function* () {
                let form = document.getElementById(id);
                if (form.enctype == "data") {
                    return yield fetch(action != null ? action : form.action, {
                        method: "POST",
                        body: new FormData(form),
                    }).then(response => {
                        if (response.ok) {
                            return response.json();
                        }
                    })
                        .then((instructions) => {
                        run(instructions);
                    });
                }
                else {
                    let formData = new FormData(form);
                    let params = new URLSearchParams();
                    for (const pair of formData) {
                        params.append(pair[0], pair[1].toString());
                    }
                    return yield fetch(action != null ? action : form.action, {
                        method: "POST",
                        body: params
                    }).then(response => {
                        if (response.ok) {
                            return response.json();
                        }
                    })
                        .then((instructions) => {
                        run(instructions);
                    });
                }
            });
        }
        remote.postForm = postForm;
        function postFormData(id, action = null) {
            return __awaiter(this, void 0, void 0, function* () {
                let form = document.getElementById(id);
                return yield fetch(action != null ? action : form.action, {
                    method: "POST",
                    body: new FormData(form),
                }).then(response => {
                    if (response.ok) {
                        return response.json();
                    }
                })
                    .then((instructions) => {
                    run(instructions);
                });
            });
        }
        remote.postFormData = postFormData;
        function parseHTML(html) {
            var t = document.createElement('template');
            t.innerHTML = html;
            return t.content;
        }
        remote.parseHTML = parseHTML;
        function run(instructions) {
            return __awaiter(this, void 0, void 0, function* () {
                if (instructions != null) {
                    for (var i = 0, len = instructions.length; i < len; i++) {
                        var instruction = instructions[i];
                        var parameters = instruction.parameters;
                        if (instruction.trace) {
                            console.log("command:" + instruction.command);
                            console.log("parameters:" + parameters);
                        }
                        try {
                            switch (instruction.command) {
                                case "innerHTML":
                                    document.getElementById(parameters[0]).innerHTML = parameters[1];
                                    break;
                                case "outerHTML":
                                    document.getElementById(parameters[0]).outerHTML = parameters[1];
                                    break;
                                case "innerText":
                                    document.getElementById(parameters[0]).innerText = parameters[1];
                                    break;
                                case "remove":
                                    {
                                        let element = document.getElementById(parameters[0]);
                                        if (element != null) {
                                            element.remove();
                                        }
                                    }
                                    break;
                                case "removeChilderen":
                                    document.getElementById(parameters[0]).replaceChildren();
                                    break;
                                case "prepend":
                                    document.getElementById(parameters[0]).prepend(parseHTML(parameters[1]));
                                    break;
                                case "append":
                                    document.getElementById(parameters[0]).append(parseHTML(parameters[1]));
                                    break;
                                case "appendChild":
                                    document.getElementById(parameters[0]).appendChild(parseHTML(parameters[1]));
                                    break;
                                case "before":
                                    document.getElementById(parameters[0]).before(parseHTML(parameters[1]));
                                    break;
                                case "after":
                                    document.getElementById(parameters[0]).after(parseHTML(parameters[1]));
                                    break;
                                case "value":
                                    document.getElementById(parameters[0]).value = parameters[1];
                                    break;
                                case "checked":
                                    document.getElementById(parameters[0]).checked = parameters[1].toLowerCase() == "true";
                                    break;
                                case "alert":
                                    alert(parameters[0]);
                                    break;
                                case "log":
                                    console.log(parameters[0]);
                                    break;
                                case "documentObject":
                                    document[parameters[0]] = parameters[1];
                                    break;
                                case "script":
                                    eval(parameters[0]);
                                    break;
                                default:
                                    if (instruction.trace) {
                                        console.log("nova-remote:invalid command=" + instruction.command);
                                    }
                            }
                        }
                        catch (ex) {
                            if (instruction.trace) {
                                console.log("nova-remote:exception=" + ex);
                            }
                        }
                    }
                }
            });
        }
        remote.run = run;
    })(remote = nova.remote || (nova.remote = {}));
})(nova || (nova = {}));
