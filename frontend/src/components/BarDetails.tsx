import type {ReactNode} from "react";
import {Link} from "react-router-dom";
import type {Bar} from "../types/auth";
import {formatOpeningHours, hasOpeningHours} from "../utils/barOpeningHours";

type BarDetailsProps = {
    bar: Bar;
    children?: ReactNode;
};

export function BarDetails({bar, children}: BarDetailsProps) {
    return (
        <article className="event-card bar-details">
            <div className="event-card-header">
                <div>
                    <h1>{bar.name}</h1>
                    <p className="bar-address">{bar.address}</p>
                </div>
                <div className="event-card-tags">
                    {hasOpeningHours(bar.opensAt, bar.closesAt) ? (
                        <span className="badge">{formatOpeningHours(bar.opensAt, bar.closesAt)}</span>
                    ) : null}
                </div>
            </div>

            <p>{bar.description ?? "Brak opisu."}</p>

            <dl className="profile-details">
                {bar.latitude != null && bar.longitude != null ? (
                    <div>
                        <dt>Lokalizacja</dt>
                        <dd>
                            {Number(bar.latitude).toFixed(5)}, {Number(bar.longitude).toFixed(5)}
                        </dd>
                    </div>
                ) : null}
                {bar.createdAt ? (
                    <div>
                        <dt>Dodano</dt>
                        <dd>
                            {new Intl.DateTimeFormat("pl-PL", {
                                dateStyle: "long",
                                timeStyle: "short",
                            }).format(new Date(bar.createdAt))}
                        </dd>
                    </div>
                ) : null}
            </dl>

            <div className="event-actions">
                <Link className="button-link" to={`/bars/${bar.id}/events`}>
                    Zobacz eventy
                </Link>
                <Link className="button-link secondary" to={`/map?bar=${bar.id}`}>
                    Pokaż na mapie
                </Link>
                {children}
            </div>
        </article>
    );
}
