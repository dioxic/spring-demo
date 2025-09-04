package com.example.demo;

import com.mongodb.*;
import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.*;
import com.mongodb.client.model.*;
import com.mongodb.client.result.UpdateResult;
import com.mongodb.connection.ConnectionPoolSettings;
import org.bson.Document;
import org.bson.UuidRepresentation;
import org.bson.conversions.Bson;

import java.util.List;
import java.util.UUID;

public class DemoDriver {

    public static void main(String[] args) {

        // a MongoClient is created to establish connectivity with the database
        // this is thread-safe and handles connection pooling internally
        // there should only be ONE MongoClient per JVM instance

        ConnectionPoolSettings cps = ConnectionPoolSettings.builder()
                .maxSize(100)
                .minSize(1)
                .build();

        MongoClientSettings mcs = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString("mongodb://localhost:27017"))
                .readConcern(ReadConcern.MAJORITY)
                .applicationName("My Java app")
                .uuidRepresentation(UuidRepresentation.JAVA_LEGACY)
                .applyToConnectionPoolSettings(block ->
                        block.applySettings(cps).build()
                )
                .build();

        try (MongoClient client = MongoClients.create(mcs)) {

            // get database and collection references
            MongoDatabase db = client.getDatabase("test");
            MongoCollection<User> userCollection = db.getCollection("user", User.class);
            MongoCollection<Order> orderCollection = db.getCollection("order", Order.class);

            // ------------------------------------------------------------------------------
            // drop collection
            userCollection.drop();

            // ------------------------------------------------------------------------------
            // insert one record into the collection
            for (int i = 0; i < 100; i++) {
                userCollection.insertOne(Util.randomUser());
            }

            // ------------------------------------------------------------------------------
            // find one user with the Filter helper class
            userCollection.find(Filters.eq("firstName", "Mike"))
                    .forEach(System.out::println);

            // ------------------------------------------------------------------------------
            // update all users where lastName=Gupta and increment the 'age' field by 2
            UpdateResult updateResult = userCollection.updateMany(
                    Filters.eq("lastName", "Gupta"),
                    Updates.inc("age", 2)
            );
            System.out.println(updateResult);

            // ------------------------------------------------------------------------------
            // aggregation framework pipeline to do a groupBy and count by firstName of users with age > 10
            List<Bson> pipeline = List.of(
                    Aggregates.match(Filters.gt("age", 10)),
                    Aggregates.group("$firstName", Accumulators.sum("count", 1))
            );
            userCollection
                    // because the return type is not a User, we switch to the generic Document class
                    .withDocumentClass(Document.class)
                    .aggregate(pipeline)
                    .forEach(System.out::println);

            // ------------------------------------------------------------------------------
            // combining multiple write operations into a single bulk write operation
            List<WriteModel<User>> writeModels = List.of(
                    new InsertOneModel<>(Util.randomUser()),
                    new UpdateManyModel<>(
                            Filters.gte("age", 18),
                            Updates.set("status", "adult")
                    ),
                    new UpdateManyModel<>(
                            Filters.lt("age", 18),
                            Updates.set("status", "child")
                    ),
                    new DeleteOneModel<>(Filters.eq("firstName", "Mike"))
            );

            // setting bulk write options (https://www.mongodb.com/docs/manual/core/bulk-write-operations/#ordered-vs-unordered-operations)
            BulkWriteOptions bwOptions = new BulkWriteOptions().ordered(false);
            // execute bulk write
            BulkWriteResult bwr = userCollection.bulkWrite(writeModels, bwOptions);
            System.out.println(bwr);

            // ------------------------------------------------------------------------------
            // performing a transaction

            ClientSession session = client.startSession();

            TransactionOptions txnOptions = TransactionOptions.builder()
                    .writeConcern(WriteConcern.MAJORITY)
                    .build();

            TransactionBody<UUID> txnBody = () -> {
                User user = Util.randomUser();
                // IMPORTANT - the session must be added for the operation to be transactional
                userCollection.insertOne(session, user);
                orderCollection.insertOne(session, Util.randomOrder(user.id()));

                return user.id();
            };

            UUID newUserId = session.withTransaction(txnBody, txnOptions);
            System.out.println("Transaction example user id: " + newUserId);


        }
    }
}
