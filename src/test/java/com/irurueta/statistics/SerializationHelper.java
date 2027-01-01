/*
 * Copyright (C) 2026 Alberto Irurueta Carro (alberto@irurueta.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.irurueta.statistics;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/**
 * Utility methods used by tests to verify that objects survive Java serialization.
 */
final class SerializationHelper {

    /**
     * Prevents instantiation of this utility class.
     */
    private SerializationHelper() {
    }

    /**
     * Serializes an object into a byte array.
     *
     * @param <T>    type of the object to serialize.
     * @param object object to serialize; may be {@code null}.
     * @return the serialized representation of the object.
     * @throws IOException if the object, or anything it references, cannot be serialized.
     */
    static <T extends Serializable> byte[] serialize(final T object) throws IOException {
        try (final var byteArrayOutputStream = new ByteArrayOutputStream()) {
            try (final var objectOutputStream = new ObjectOutputStream(byteArrayOutputStream)) {
                objectOutputStream.writeObject(object);
            }

            return byteArrayOutputStream.toByteArray();
        }
    }

    /**
     * Deserializes an object from a byte array.
     *
     * @param <T>   expected type of the deserialized object.
     * @param bytes serialized representation of an object; must not be {@code null}.
     * @return the deserialized object, or {@code null} if a {@code null} reference was serialized.
     * @throws IOException            if the bytes cannot be read as a serialized object.
     * @throws ClassNotFoundException if the class of the serialized object cannot be found.
     */
    @SuppressWarnings("unchecked")
    static <T extends Serializable> T deserialize(final byte[] bytes) throws IOException, ClassNotFoundException {
        try (final var byteArrayInputStream = new ByteArrayInputStream(bytes)) {
            try (final var objectInputStream = new ObjectInputStream(byteArrayInputStream)) {
                return (T) objectInputStream.readObject();
            }
        }
    }
}
