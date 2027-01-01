# Database comparisons

AngryDB is intended for workloads that maintain aggregates as data arrives and serve the results through point lookups or sorted key-range scans. The comparisons below explain the design motivation; they are not benchmark results.

## Apache Accumulo

[Apache Accumulo](https://accumulo.apache.org/) is the closest match in purpose: it is a distributed sorted key-value store, and its iterator framework supports server-side aggregation through combiners. Combiners can combine values during scans and compactions.

Accumulo's distributed storage model uses the Hadoop filesystem API and typically relies on HDFS. Local filesystems are not recommended for distributed production deployments. AngryDB will optimize for node-local SSDs and put data placement under the database's control as it moves toward shared-nothing distribution.

## ClickHouse

[ClickHouse's `AggregatingMergeTree`](https://clickhouse.com/docs/engines/table-engines/mergetree-family/aggregatingmergetree) is a close match for AngryDB's aggregation model. It stores aggregate-function states and combines states for rows with the same sorting key as parts merge. Queries can merge states across parts as needed.

ClickHouse is a columnar OLAP database. MergeTree's sparse primary index narrows a query to ranges of rows; it does not locate an individual record directly. Reading granules for individual keys can be a significant source of overhead for point-lookup-heavy workloads. AngryDB treats point lookups and sorted range scans as primary serving operations.

## StarRocks

[StarRocks Aggregate Key tables](https://docs.starrocks.io/docs/table_design/table_types/aggregate_table/) combine values for rows with the same key using aggregation types declared on value columns. This gives StarRocks native incremental aggregation, but the supported aggregation types depend on the column type and engine version. The table model offers a more constrained set of aggregation choices than a general mergeable-state abstraction aims to provide.

AngryDB's goal is to make mergeable states part of the sorted key-value model for real-time serving.

## RocksDB

[RocksDB](https://rocksdb.org/) is an embedded sorted key-value engine with point lookups, ordered iteration, and [merge operators](https://github.com/facebook/rocksdb/wiki/Merge-Operator) for application-defined update logic. Merge operands can be combined during reads and compaction.

Applications using RocksDB for this workload have to define their own merge semantics, tune the engine for their workload, and build the serving and distribution layers around it. AngryDB aims to offer those capabilities as part of a standalone database.
