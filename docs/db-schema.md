# Database Schema Design

## Technology Choice: PostgreSQL

SQL was chosen because we have multiple one-to-many relationships in the data. i.e. Restaurants have many cusinies, and many deals.

PostgreSQL was specifically chosen as the database host because it supports range type querying. This Allows us to query deals that are active at a current time, or deals that are active during a time range. It will also support the busiest simultaneous window lookup from Part 2.

## Database Schema

```mermaid
erDiagram
    RESTAURANTS {
        uuid        id          PK  "Internal surrogate key"
        varchar     object_id   UK  "Upstream UUID from JSON feed"
        varchar     name            "Restaurant display name"
        varchar     address1        "Street address"
        varchar     suburb          "Suburb / area"
        text        image_link      "URL to restaurant image"
        varchar     open            "Operating open time  (12-hr e.g. 3:00pm)"
        varchar     close           "Operating close time (12-hr e.g. 9:00pm)"
        timestamptz synced_at       "Last upstream fetch timestamp"
    }

    CUISINES {
        uuid    id      PK  "Internal surrogate key"
        varchar name    UK  "Cuisine label e.g. Italian"
    }

    RESTAURANT_CUISINES {
        uuid    restaurant_id   FK  "References restaurants.id (PK part 1)"
        uuid    cuisine_id      FK  "References cuisines.id    (PK part 2)"
    }

    DEALS {
        uuid        id              PK  "Internal surrogate key"
        varchar     object_id       UK  "Upstream UUID from JSON feed"
        uuid        restaurant_id   FK  "References restaurants.id"
        smallint    discount            "Discount % e.g. 50 means 50% off"
        boolean     dine_in             "Dine-in only flag"
        boolean     lightning           "Flash/lightning deal flag"
        varchar     open                "Deal-specific open override (12-hr)"
        varchar     close               "Deal-specific close override (12-hr)"
        varchar     start               "Deal active start (12-hr)"
        varchar     end                 "Deal active end (12-hr)"
        integer     qty_left            "Remaining claim quantity"
        timestamptz synced_at           "Last upstream fetch timestamp"
    }

    RESTAURANTS     ||--o{ RESTAURANT_CUISINES : "has"
    CUISINES        ||--o{ RESTAURANT_CUISINES : "tagged on"
    RESTAURANTS     ||--o{ DEALS               : "has deals"
```

## Schema Notes

### `RESTAURANTS`
Each item from the upstream url provides a single row in the restaurant table.

All data from the API is captured in the row, with additional items for `id` and `synced_at`.

I have chosen to use an additional `id` field as the primary key because the object_id may be controlled by an external source and as such may change underneath us.

The `synced_at` field also allows for cache invalidation and time-to-live on data. If it becomes stale, we can refresh the data.

`open` / `close` are kept as `varchar` rather than `time` because the upstream data uses 12-hour format strings.

One `restaurant` has 0 or more `cuisine`

One `restaurant` has 0 or more `deal`

### `CUISINES`
Each unique cuisine label is stored only once. Multiple restaurants can share the same cuisine via `restaurant_cuisines`. This avoids duplication and means renaming a cuisine only requires updating one row. It also enables efficient lookups for restaurants by cuisine type later on.

### `RESTAURANT_CUISINES`
Junction table linking restaurants to cuisines with a many-to-many relationship. We can use a composite key to prevent duplication when updating the table.

### `DEALS`
Each restaurant deal has it's own row in `deals` because deals have a limited quantity, and therefore are tied directly to a specific restaurant.


`discount` is stored as `smallint` rather than a string, enabling numeric comparisons and sorting. This is a percentage, so falls between 0 and 100.

`dine_in` and `lightning` are stored as `boolean` rather than the upstream `"true"`/`"false"` strings for simplicity.

Although the app would prefer there to only be on pair between `start/end` and `open/close` the database still stores them because there may be other consumers of the data that need this distinction. They are stored as `varchar` rather than `time` because the upstream data uses 12-hour format strings.