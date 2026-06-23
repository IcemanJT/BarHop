import type {BarFormValues, CreateBarRequest} from "../types/auth";

export function barFormValuesToRequest(values: BarFormValues): CreateBarRequest {
    const latitude = values.latitude.trim() ? Number(values.latitude) : null;
    const longitude = values.longitude.trim() ? Number(values.longitude) : null;
    const opensAt = values.opensAt.trim() ? values.opensAt.trim() : null;
    const closesAt = values.closesAt.trim() ? values.closesAt.trim() : null;

    return {
        name: values.name.trim(),
        description: values.description.trim() ? values.description.trim() : null,
        address: values.address.trim(),
        latitude,
        longitude,
        opensAt,
        closesAt,
    };
}
