import type { JSX } from 'preact';

/** Small inline SVG icons (Lucide-style geometry, 24px grid, 1.75 stroke) so the UI never uses emoji as icons. */
function Svg({ children, ...rest }: JSX.SVGAttributes<SVGSVGElement>) {
	return (
		<svg
			width="20"
			height="20"
			viewBox="0 0 24 24"
			fill="none"
			stroke="currentColor"
			stroke-width="1.75"
			stroke-linecap="round"
			stroke-linejoin="round"
			aria-hidden="true"
			{...rest}
		>
			{children}
		</svg>
	);
}

export const LibraryIcon = () => (
	<Svg>
		<path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20" />
		<path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z" />
	</Svg>
);

export const HistoryIcon = () => (
	<Svg>
		<path d="M3 12a9 9 0 1 0 3-6.7L3 8" />
		<path d="M3 3v5h5" />
		<path d="M12 7v5l3 2" />
	</Svg>
);

export const ExploreIcon = () => (
	<Svg>
		<circle cx="12" cy="12" r="9" />
		<path d="m15.5 8.5-2 5-5 2 2-5 5-2z" />
	</Svg>
);

export const DownloadIcon = () => (
	<Svg>
		<path d="M12 3v12" />
		<path d="m7 10 5 5 5-5" />
		<path d="M4 19h16" />
	</Svg>
);

export const SettingsIcon = () => (
	<Svg>
		<circle cx="12" cy="12" r="3" />
		<path d="M19.4 15a1.7 1.7 0 0 0 .3 1.9l.1.1a2 2 0 1 1-2.8 2.8l-.1-.1a1.7 1.7 0 0 0-1.9-.3 1.7 1.7 0 0 0-1 1.5V21a2 2 0 1 1-4 0v-.1a1.7 1.7 0 0 0-1.1-1.5 1.7 1.7 0 0 0-1.9.3l-.1.1a2 2 0 1 1-2.8-2.8l.1-.1a1.7 1.7 0 0 0 .3-1.9 1.7 1.7 0 0 0-1.5-1H3a2 2 0 1 1 0-4h.1a1.7 1.7 0 0 0 1.5-1.1 1.7 1.7 0 0 0-.3-1.9l-.1-.1a2 2 0 1 1 2.8-2.8l.1.1a1.7 1.7 0 0 0 1.9.3h.1a1.7 1.7 0 0 0 1-1.5V3a2 2 0 1 1 4 0v.1a1.7 1.7 0 0 0 1 1.5 1.7 1.7 0 0 0 1.9-.3l.1-.1a2 2 0 1 1 2.8 2.8l-.1.1a1.7 1.7 0 0 0-.3 1.9v.1a1.7 1.7 0 0 0 1.5 1H21a2 2 0 1 1 0 4h-.1a1.7 1.7 0 0 0-1.5 1z" />
	</Svg>
);

export const SearchIcon = () => (
	<Svg>
		<circle cx="11" cy="11" r="7" />
		<path d="m20 20-3.5-3.5" />
	</Svg>
);

export const BookmarkIcon = () => (
	<Svg>
		<path d="M6 3h12v18l-6-4-6 4V3z" />
	</Svg>
);

export const UpdatesIcon = () => (
	<Svg>
		<path d="M21 12a9 9 0 0 1-15 6.7L3 16" />
		<path d="M3 21v-5h5" />
		<path d="M3 12a9 9 0 0 1 15-6.7L21 8" />
		<path d="M21 3v5h-5" />
	</Svg>
);

export const ReposIcon = () => (
	<Svg>
		<path d="M12 3 3 7l9 4 9-4-9-4z" />
		<path d="m3 12 9 4 9-4" />
		<path d="m3 17 9 4 9-4" />
	</Svg>
);

export const ArrowLeftIcon = () => (
	<Svg>
		<path d="m15 18-6-6 6-6" />
	</Svg>
);

export const ArrowRightIcon = () => (
	<Svg>
		<path d="m9 18 6-6-6-6" />
	</Svg>
);
