'use strict';
const { contextBridge, ipcRenderer } = require('electron');

contextBridge.exposeInMainWorld('monogatariDesktop', {
	request: (req) => ipcRenderer.invoke('http:request', req),
	setImageHeaders: (url, headers) => ipcRenderer.invoke('media:headers', url, headers),
	info: () => ipcRenderer.invoke('app:info'),
	onNavigate: (cb) => {
		const handler = (_event, route) => cb(route);
		ipcRenderer.on('app:navigate', handler);
		return () => ipcRenderer.removeListener('app:navigate', handler);
	},
	version: 'desktop',
});
