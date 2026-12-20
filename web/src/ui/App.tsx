import { useEffect, useRef, useState } from 'preact/hooks';
import { href, useRoute } from './router';
import { Toasts } from './components';
import { applyTheme } from '../core/settings';
import { isDesktop } from '../core/http';
import {
	BookmarkIcon,
	DownloadIcon,
	ExploreIcon,
	HistoryIcon,
	LibraryIcon,
	ReposIcon,
	SearchIcon,
	SettingsIcon,
	UpdatesIcon,
} from './icons';
import { LibraryPage } from './pages/Library';
import { HistoryPage } from './pages/History';
import { ExplorePage } from './pages/Explore';
import { BrowsePage } from './pages/Browse';
import { DetailsPage } from './pages/Details';
import { ReaderPage } from './pages/Reader';
import { ReposPage } from './pages/Repos';
import { SettingsPage } from './pages/Settings';
import { SourceSettingsPage } from './pages/SourceSettings';
import { DownloadsPage } from './pages/Downloads';
import { BookmarksPage } from './pages/Bookmarks';
import { SearchPage } from './pages/Search';
import { UpdatesPage } from './pages/Updates';
import { requestPersistence } from '../core/db';

const NAV = [
	{ id: '', label: 'Library', icon: LibraryIcon, key: '1' },
	{ id: 'history', label: 'History', icon: HistoryIcon, key: '2' },
	{ id: 'explore', label: 'Explore', icon: ExploreIcon, key: '3' },
	{ id: 'downloads', label: 'Offline', icon: DownloadIcon, key: '4' },
	{ id: 'settings', label: 'Settings', icon: SettingsIcon, key: '5' },
];

const TOOLS = [
	{ id: 'bookmarks', label: 'Bookmarks', icon: BookmarkIcon },
	{ id: 'updates', label: 'Updates', icon: UpdatesIcon },
	{ id: 'repos', label: 'Source repositories', icon: ReposIcon },
];

function goTo(id: string) {
	location.hash = href(id).replace(/^#/, '') || '/';
}

function GlobalSearch() {
	const [q, setQ] = useState('');
	const input = useRef<HTMLInputElement>(null);
	useEffect(() => {
		const onKey = (e: KeyboardEvent) => {
			if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') {
				e.preventDefault();
				input.current?.focus();
				input.current?.select();
			}
		};
		addEventListener('keydown', onKey);
		return () => removeEventListener('keydown', onKey);
	}, []);
	return (
		<form
			class="topbar-search"
			role="search"
			onSubmit={(e) => {
				e.preventDefault();
				const query = q.trim();
				if (query) location.hash = href('search') + '?q=' + encodeURIComponent(query);
			}}
		>
			<span class="topbar-search-icon">
				<SearchIcon />
			</span>
			<input
				ref={input}
				class="input"
				type="search"
				placeholder="Search all installed sources…"
				aria-label="Search all installed sources"
				value={q}
				onInput={(e) => setQ((e.target as HTMLInputElement).value)}
			/>
			<kbd class="kbd" aria-hidden="true">
				Ctrl K
			</kbd>
		</form>
	);
}

function Body() {
	const { path, query } = useRoute();
	const [a, b, c, d] = path;
	switch (a) {
		case undefined:
			return <LibraryPage />;
		case 'history':
			return <HistoryPage />;
		case 'explore':
			return <ExplorePage />;
		case 'search':
			return <SearchPage query={query.get('q') ?? ''} />;
		case 'source':
			return <BrowsePage sourceId={Number(b)} initialQuery={query.get('q') ?? ''} />;
		case 'title':
			return <DetailsPage key={b + c} sourceId={Number(b)} url={c} />;
		case 'read':
			return <ReaderPage key={b + c + d} sourceId={Number(b)} titleUrl={c} chapterUrl={d} startPage={Number(query.get('p') ?? 0)} />;
		case 'repos':
			return <ReposPage />;
		case 'downloads':
			return <DownloadsPage />;
		case 'bookmarks':
			return <BookmarksPage />;
		case 'updates':
			return <UpdatesPage />;
		case 'settings':
			return <SettingsPage />;
		case 'source-settings':
			return <SourceSettingsPage sourceId={Number(b)} />;
		default:
			return <LibraryPage />;
	}
}

export function App() {
	const { path } = useRoute();
	const reading = path[0] === 'read';
	useEffect(() => {
		applyTheme();
		void requestPersistence();
	}, []);
	useEffect(() => {
		// Desktop shell menu (File / Go / View) sends routes through the preload bridge.
		const desktop = (window as any).monogatariDesktop;
		if (typeof desktop?.onNavigate !== 'function') return;
		return desktop.onNavigate((target: string) => {
			if (typeof target === 'string' && target.startsWith('/')) location.hash = target;
		});
	}, []);
	useEffect(() => {
		const onKey = (e: KeyboardEvent) => {
			if (!e.altKey || e.ctrlKey || e.metaKey) return;
			const n = NAV.find((x) => x.key === e.key);
			if (n) {
				e.preventDefault();
				goTo(n.id);
			}
		};
		addEventListener('keydown', onKey);
		return () => removeEventListener('keydown', onKey);
	}, []);
	const current = path[0] ?? '';
	return (
		<div class={'shell' + (reading ? ' reading' : '')}>
			{!reading && (
				<nav class="nav" aria-label="Main">
					<a class="brand" href="#/">
						<img src="./icons/icon-192.png" alt="" width="34" height="34" />
						<span class="brand-text">
							<strong>Monogatari</strong>
							<small>Manga · Novels · Anime</small>
						</span>
					</a>
					<div class="nav-section">Browse</div>
					{NAV.filter((n) => n.id !== 'settings').map((n) => {
						const Icon = n.icon;
						return (
							<a
								key={n.id}
								href={href(n.id).replace(/\/$/, '') || '#/'}
								class={'nav-item' + (current === n.id ? ' active' : '')}
								aria-current={current === n.id ? 'page' : undefined}
								title={`${n.label} (Alt+${n.key})`}
							>
								<span class="nav-icon" aria-hidden="true">
									<Icon />
								</span>
								<span class="nav-label">{n.label}</span>
								<span class="nav-key" aria-hidden="true">
									{n.key}
								</span>
							</a>
						);
					})}
					<div class="nav-tools">
						<div class="nav-section">Tools</div>
						{TOOLS.map((n) => {
							const Icon = n.icon;
							return (
								<a
									key={n.id}
									href={href(n.id).replace(/\/$/, '')}
									class={'nav-item' + (current === n.id ? ' active' : '')}
									aria-current={current === n.id ? 'page' : undefined}
								>
									<span class="nav-icon" aria-hidden="true">
										<Icon />
									</span>
									<span class="nav-label">{n.label}</span>
								</a>
							);
						})}
					</div>
					<div class="spacer" />
					{NAV.filter((n) => n.id === 'settings').map((n) => {
						const Icon = n.icon;
						return (
							<a
								key={n.id}
								href={href(n.id).replace(/\/$/, '')}
								class={'nav-item' + (current === n.id ? ' active' : '')}
								aria-current={current === n.id ? 'page' : undefined}
								title={`${n.label} (Alt+${n.key})`}
							>
								<span class="nav-icon" aria-hidden="true">
									<Icon />
								</span>
								<span class="nav-label">{n.label}</span>
								<span class="nav-key" aria-hidden="true">
									{n.key}
								</span>
							</a>
						);
					})}
					<div class="nav-foot muted">{isDesktop() ? 'Windows desktop' : 'Web app'}</div>
				</nav>
			)}
			<div class="workspace">
				{!reading && (
					<header class="topbar">
						<div class="topbar-title">{NAV.find((n) => n.id === current)?.label ?? (current === 'bookmarks' ? 'Bookmarks' : current === 'updates' ? 'Updates' : current === 'repos' ? 'Source repositories' : 'Monogatari')}</div>
						<GlobalSearch />
					</header>
				)}
				<main class="main">
					<Body />
				</main>
			</div>
			<Toasts />
		</div>
	);
}
